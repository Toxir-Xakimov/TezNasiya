# TezNasiya — BNPL (Nasiya) & Micro-Credit Backend Engine

A Java / Spring Boot backend engine for Buy Now, Pay Later (installment) checkout, credit limit evaluation, repayment schedules, and merchant payouts.

## Problem & Solution
Many customers cannot pay full price upfront for large purchases, while traditional loans take days to approve. TezNasiya solves this by evaluating a buyer's credit profile, splitting a purchase into exact monthly installments, settling the partner merchant immediately (minus a platform fee), and tracking repayments and overdue penalties.

## Tech Stack
- **Language & Framework:** Java 21, Spring Boot 3.4 (Web, Data JPA, Validation)
- **Database & Migrations:** PostgreSQL 16, Flyway (`ddl-auto: validate`)
- **API Documentation:** Swagger / OpenAPI 3
- **Infrastructure:** Docker & Docker Compose
- **Planned / Upcoming:** Spring Security (JWT), Redis (Idempotency), Scheduled overdue jobs

## Key Engineering Highlights
- **Exact Financial Math:** Uses `BigDecimal` (`RoundingMode.HALF_EVEN`) for all calculations and pushes any `0.01` rounding remainder to the final installment so schedules match the total down to the exact tiyin.
- **Schema Integrity:** Database-level `CHECK` constraints and versioned Flyway migrations prevent negative balances or invalid statuses.

## Database Tables
- `users` — Customers, merchants, and admins
- `credit_profiles` — Credit score, approved limit, and available limit
- `merchants` — Partner shops, commission rate, and balance
- `installment_contracts` — Purchase agreements (3, 6, or 12 months)
- `repayment_schedules` — Monthly due dates, principal/markup split, penalties, and payment status
- `ledger_transactions` — Immutable audit log for payouts, fees, repayments, and penalties

## Project Roadmap
- [x] Project setup, Docker Compose (PostgreSQL + Redis), Flyway schema
- [x] `BigDecimal` installment schedule calculator
- [ ] JPA entities, repositories, and credit scoring engine
- [ ] BNPL checkout (`PESSIMISTIC_WRITE` limit locking) & repayments
- [ ] JWT authentication & role-based access control
- [ ] Redis idempotency keys & scheduled overdue penalty job

## How to Run Locally
1. **Clone the repository**
   ```bash
   git clone [https://github.com/](https://github.com/)<your-username>/teznasiya-core.git
   cd teznasiya-core
