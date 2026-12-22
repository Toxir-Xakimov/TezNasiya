ALTER TABLE ledger_transactions
DROP CONSTRAINT ledger_transactions_entry_type_check;

ALTER TABLE ledger_transactions
    ADD CONSTRAINT ledger_transactions_entry_type_check
        CHECK (entry_type IN ('MERCHANT_PAYOUT', 'PLATFORM_FEE', 'CUSTOMER_REPAYMENT', 'LATE_PENALTY'));