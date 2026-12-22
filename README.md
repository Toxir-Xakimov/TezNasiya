# TezNasiya — BNPL (Nasiya) & Micro-Credit Backend Engine

A production-style Java / Spring Boot backend engine for **Buy Now, Pay Later (*nasiya*)** installment checkout, deterministic credit scoring, exact monthly repayment schedules, instant merchant settlement, overdue penalty automation, and an append-only financial audit ledger.

## Problem & Solution
Many buyers cannot pay full price upfront for higher-ticket purchases, while traditional bank loans take days to process. **TezNasiya** solves this by:
1. Scoring each customer deterministically from income and contract history to issue an instant credit limit (`2×` or `3×` monthly income).
2. Locking funds atomically during checkout, splitting purchases into tiyin-accurate monthly installments (`3`, `6`, or `12` months), and settling the partner merchant immediately minus a `3.00%` platform fee.
3. Tracking repayments with database-enforced idempotency, applying daily overdue penalties automatically, and recording every monetary event in an immutable audit ledger.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot `4.2.1` (Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server, Flyway)
- **Database & Migrations:** PostgreSQL 16, Flyway (`V1–V3`, `spring.jpa.hibernate.ddl-auto: validate`, `open-in-view: false`)
- **Authentication & Authorization:** Stateless HS256 JWT (Spring Security OAuth2 Resource Server / Nimbus) with role-based and ownership-based access control
- **API Documentation:** `springdoc-openapi-starter-webmvc-ui` `3.2.1` (Swagger UI with Bearer JWT authorization)
- **Testing:** JUnit 5, AssertJ, Maven Surefire
- **Infrastructure:** Docker & Docker Compose

## Architecture & Key Engineering Highlights
- **Exact Financial Math (`BigDecimal`):** All money calculations use `BigDecimal` with `RoundingMode.HALF_EVEN` and PostgreSQL `NUMERIC(15, 2)`. Any `0.01` rounding remainder is pushed into the final installment so the sum matches down to the exact tiyin (e.g., `1,000,000.00` UZS at `10%` over 3 months → `366,666.66`, `366,666.66`, `366,666.68` = `1,100,000.00`).
- **Concurrency & Deadlock Prevention:** Checkout acquires `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) locks on `CreditProfile` and `Merchant` in a consistent order (`CreditProfile` → `Merchant`) inside a single `@Transactional` boundary to prevent double-spending limits and lost balance updates.
- **PostgreSQL-Backed Idempotency & Immutable Ledger:** Every monetary event (`MERCHANT_PAYOUT`, `PLATFORM_FEE`, `CUSTOMER_REPAYMENT`, `LATE_PENALTY`) is appended to `ledger_transactions` with a `UNIQUE` `idempotency_key`. No `PUT`, `PATCH`, or `DELETE` endpoints exist for ledger entries. Duplicate repayment requests and duplicate same-day penalty runs are blocked at both the application and database layers.
- **Server-Side Pricing & Anti-Fraud:** Markup rates are resolved strictly server-side from `termMonths` (`3` → `10.00%`, `6` → `18.00%`, `12` → `30.00%`), merchant commission is locked server-side at `3.00%`, public signup always assigns `CUSTOMER`, and merchant owners are blocked from purchasing from their own shops.
- **Defense-in-Depth Security (JWT + RBAC + IDOR Protection):** Combines fail-closed `SecurityFilterChain` rules with `@EnableMethodSecurity` and `@PreAuthorize` checks (comparing resource ownership against the JWT `sub` claim and `@contractSecurity.isOwner(...)`). Password hashes are omitted from all API responses.
- **Automated Overdue Penalty Engine:** A daily `@Scheduled` job (`0 5 0 * * *`, `Asia/Tashkent`) flips past-due `UPCOMING` schedules and `ACTIVE` contracts to `OVERDUE`, adds a `0.5%` daily penalty on `principal_due`, and logs `LATE_PENALTY` with deterministic per-day keys (`penalty-{scheduleId}-{date}`). Includes an admin simulation endpoint for live testing.
- **Immutable Flyway Migrations (`V1–V3`):**
   - `V1__init_schema.sql` — 6 normalized tables with `NUMERIC(15, 2)` columns, `CHECK` constraints, `UNIQUE` rules, and targeted indexes.
   - `V2__fix_ledger_contract_fk.sql` — Corrects `ledger_transactions_contract_id_fkey` to reference `installment_contracts(id)`.
   - `V3__fix_ledger_entry_type_check.sql` — Aligns `ledger_transactions_entry_type_check` with `LedgerEntryType` (`MERCHANT_PAYOUT`, `PLATFORM_FEE`, `CUSTOMER_REPAYMENT`, `LATE_PENALTY`).

## Core Business Rules

### Credit Scoring (`0–1000`)
| Factor | Rule |
| :--- | :--- |
| Base score | Starts at `500` |
| Monthly income bonus | `3M+` UZS: `+50` · `5M+` UZS: `+120` · `10M+` UZS: `+200` |
| Paid-off contracts | `+50` per `PAID_OFF` contract (capped at `+200`) |
| Overdue contracts | `-150` per `OVERDUE` contract |
| Bounds | Strictly clamped between `0` and `1000` |
| Decision & limit | Income `= 0` or score `< 450` → `REJECTED` (`0.00`) · `450–649` → `APPROVED` (`2×` income) · `650+` → `APPROVED` (`3×` income) |

### Installment Terms & Fees
| Parameter | Value |
| :--- | :--- |
| `3` months markup | `10.00%` |
| `6` months markup | `18.00%` |
| `12` months markup | `30.00%` |
| Platform merchant commission | `3.00%` (deducted from instant merchant payout) |
| Overdue penalty | `0.5%` / day on `principal_due` (idempotent per schedule per date) |

## Database Schema (6 Tables)
| Table | Purpose |
| :--- | :--- |
| `users` | Customers, merchants, and admins (`phone`, 14-digit `pinfl`, `monthly_income`, `role`, `password_hash`) |
| `credit_profiles` | One-to-one credit score (`0–1000`), `approved_limit`, `available_limit` (`<= approved_limit`), and status (`PENDING`, `APPROVED`, `REJECTED`, `FROZEN`) |
| `merchants` | Partner shops linked via `owner_id` (one owner can run multiple shops), unique 9-digit `inn`, `commission_percent`, and `balance` |
| `installment_contracts` | Purchase agreements (`principal_amount`, `markup_rate`, `total_payable`, `term_months` in `3/6/12`, `status` in `ACTIVE/PAID_OFF/OVERDUE/DEFAULTED`) |
| `repayment_schedules` | Monthly installment rows (`UNIQUE(contract_id, installment_number)`), due dates, principal/markup split, `penalty_fee`, `paid_amount`, and status (`UPCOMING/PAID/OVERDUE`) |
| `ledger_transactions` | Append-only audit log (`contract_id`, nullable `schedule_id`, `amount > 0`, `entry_type`, unique `idempotency_key`, `created_at`) |

## API Endpoints & Access Matrix

| Method | Endpoint | Access / Role | Notes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Always assigns `CUSTOMER` role |
| `POST` | `/api/v1/auth/login` | Public | Returns Bearer JWT (`accessToken`) |
| `POST` | `/api/v1/users` | `ADMIN` | Creates `CUSTOMER`, `MERCHANT`, or `ADMIN` |
| `GET` | `/api/v1/users` | `ADMIN` | Lists all users (no password hashes) |
| `GET` | `/api/v1/users/{id}` | `ADMIN` or Owner | Ownership matched against JWT `sub` |
| `POST` | `/api/v1/merchants/create` | `ADMIN` or `MERCHANT` | `ownerId` must match caller (for `MERCHANT`) and have `MERCHANT` role; fee locked at `3.00%` |
| `GET` | `/api/v1/merchants/all` | Authenticated | Lists all partner shops |
| `GET` | `/api/v1/merchants/{id}` | Authenticated | Lookup by shop primary key (`merchants.id`) |
| `POST` | `/api/v1/credit/users/{userId}/evaluate` | `ADMIN` or Owner | Computes score & approved limit |
| `GET` | `/api/v1/credit/users/{userId}` | `ADMIN` or Owner | Retrieves current credit profile |
| `POST` | `/api/v1/contracts` | `ADMIN` or `CUSTOMER` | Atomic BNPL checkout + schedule + merchant payout |
| `GET` | `/api/v1/contracts/{id}` | `ADMIN` or Owner | Enforced via `@contractSecurity.isOwner` |
| `GET` | `/api/v1/contracts?customerId=...` | `ADMIN` or Owner | Lists customer contracts & schedules |
| `POST` | `/api/v1/contracts/{id}/pay` | `ADMIN` or Owner | Requires unique `Idempotency-Key` header; restores `principal_due` only |
| `GET` | `/api/v1/ledger` | `ADMIN` | Append-only audit log (optional `?contractId=...`) |
| `POST` | `/api/v1/admin/jobs/simulate-overdue` | `ADMIN` | Manual trigger for overdue job (optional `?asOfDate=YYYY-MM-DD`) |

## Project Structure
```text
src/main/java/uz/teznasiya/
├── TezNasiyaApplication.java       # Entry point (@EnableScheduling)
├── admin/controller/               # Admin overdue job trigger
├── auth/                           # Register/login DTOs, service, controller
├── config/                         # SecurityConfig (JWT/RBAC), OpenApiConfig
├── contract/                       # Checkout, ScheduleCalculator, OverduePenalty, ContractSecurity
├── credit/                         # CreditScoringService, CreditProfileService, controller
├── exception/                      # GlobalExceptionHandler & standardized error responses
├── ledger/                         # Append-only LedgerTransaction model, repo, read API
├── merchant/                       # Partner shop creation & lookup
└── user/                           # User entity, DTOs (passwordHash excluded), admin/owner API
src/main/resources/
├── application.yaml
└── db/migration/
    ├── V1__init_schema.sql
    ├── V2__fix_ledger_contract_fk.sql
    └── V3__fix_ledger_entry_type_check.sql
src/test/java/uz/teznasiya/
├── contract/service/ScheduleCalculatorServiceTest.java
└── credit/service/CreditScoringServiceTest.java
```

## Running Locally

### Prerequisites
- **Java 21**
- **Docker Desktop** (for PostgreSQL 16)

### 1. Clone the Repository
```bash
git clone [https://github.com/Toxir-Xakimov/TezNasiya.git](https://github.com/Toxir-Xakimov/TezNasiya.git)
cd TezNasiya
```

### 2. Start PostgreSQL
```bash
docker compose up -d
```

### 3. Configure Environment Variables (Optional)
`application.yaml` uses safe local defaults matching `docker-compose.yml` and accepts overrides via environment variables:

| Variable | Description |
| :--- | :--- |
| `DB_URL` | JDBC PostgreSQL URL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | HS256 signing secret (minimum 32 bytes) |

### 4. Run the Application
- **Windows (PowerShell):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **macOS / Linux:**
  ```bash
  ./mvnw spring-boot:run
  ```

Flyway automatically applies `V1–V3` on startup and Hibernate validates every entity against PostgreSQL.

### 5. Explore via Swagger UI
Open **`http://localhost:8080/swagger-ui.html`**
1. Call `POST /api/v1/auth/register` (or `/login`) and copy `accessToken`.
2. Click **Authorize**, paste the token (without the `Bearer ` prefix), and test protected endpoints.
3. To test `ADMIN` endpoints (`GET /api/v1/ledger`, `POST /api/v1/users`, `/simulate-overdue`), promote a test account in PostgreSQL and log in again for a fresh token:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE phone = 'YOUR_PHONE';
   ```

## Testing
Pure unit tests run in isolation with **no Docker or database required** (`12/12` passing):
```powershell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```
- **`ScheduleCalculatorServiceTest`** — Verifies exact `BigDecimal` rounding remainder distribution down to the tiyin and rejects invalid inputs.
- **`CreditScoringServiceTest`** — Verifies income/history tiers, the `650` multiplier threshold, the `+200` history cap, `0–1000` clamping, zero-salary rejection, and invalid input guards.

## Roadmap / Future Enhancements
- Exportable Postman collection & ER diagram
- Containerized API `Dockerfile` alongside PostgreSQL
- Testcontainers-based integration test suite
- External payment gateway integration (Click / Payme / Uzum)