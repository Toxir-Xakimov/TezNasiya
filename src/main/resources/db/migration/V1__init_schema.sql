create table users (
    id uuid primary key default gen_random_uuid(),
    fullname varchar(150) not null,
    phone varchar(20) not null unique,
    pinfl varchar(24) not null unique,
    monthly_income numeric(15, 2) not null check ( monthly_income >= 0 ),
    role varchar (20) not null check (role in ('CUSTOMER', 'MERCHANT', 'ADMIN')),
    password_hash varchar(255) not null,
    created_at timestamptz not null default now()
);

create table credit_profiles (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null unique references users(id),
    credit_score integer not null check (credit_score between 0 and 1000),
    approved_limit numeric(15,2) not null check ( approved_limit >= 0 ),
    available_limit numeric(15,2) not null check ( available_limit >= 0 ),
    status varchar(20) not null check ( status in ('PENDING', 'APPROVED', 'FROZEN', 'REJECTED')),
    updated_at timestamptz not null default now(),
    constraint chk_available_lte_approved check (available_limit <= approved_limit)
);

create table merchants (
    id uuid primary key default gen_random_uuid(),
    owner_id uuid not null references users(id),
    shop_name varchar(150) not null,
    inn varchar(9) not null unique,
    commission_percent numeric(5,2) not null default 3.00 check ( commission_percent between 0 and 100),
    balance numeric(15,2) not null default 0.00 check ( balance >= 0 ),
    created_at timestamptz not null default now()
);


create table installment_contracts(
    id uuid primary key not null default gen_random_uuid(),
    customer_id uuid not null references users(id),
    merchant_id uuid not null references merchants(id),
    item_name varchar(200) not null,
    principal_amount numeric(15, 2) not null check ( principal_amount >= 0),
    markup_rate numeric (5,2) not null check ( markup_rate >= 0 ),
    total_payable numeric(15,2) not null check (total_payable >= principal_amount),
    term_months integer not null check ( term_months in ('3', '6', '12') ),
    status varchar(20) not null check ( status in ('ACTIVE', 'PAID_OFF', 'OVERDUE', 'DEFAULTED') ),
    created_at timestamptz not null default now()
);


create table repayment_schedules(
    id uuid primary key not null default gen_random_uuid(),
    contract_id uuid not null references installment_contracts(id),
    installment_number integer not null check ( installment_number >= 1 ),
    due_date date not null,
    principal_due numeric(15,2) not null check ( principal_due >= 0 ),
    markup_due numeric(15,2) not null check ( markup_due >= 0 ),
    penalty_fee numeric(15,2) not null default 0.00 check ( penalty_fee >= 0 ),
    paid_amount numeric(15,2) not null default 0.00 check ( paid_amount >= 0 ),
    status varchar(20) not null check ( status in ('PAID', 'UPCOMING', 'OVERDUE') ),
    unique (contract_id, installment_number)
);



create table ledger_transactions(
    id uuid primary key default gen_random_uuid(),
    contract_id uuid references repayment_schedules(id),
    schedule_id uuid references repayment_schedules(id),
    amount numeric(15,2) not null check ( amount >= 0 ),
    entry_type varchar(20) not null check ( entry_type in ('MERCHANT_PAYOUT', 'PLATFORM_FEE', 'CUSTOMER_PAYMENT', 'LATE_PENALTY') ),
    idempotency_key varchar(100) not null unique,
    created_at timestamptz not null default now()
);



create index idx_contracts_customer on installment_contracts(customer_id);
create index idx_schedule_contract_status on repayment_schedules(contract_id, status);
create index idx_schedules_due_date on repayment_schedules(due_date) where status = 'UPCOMING';