ALTER TABLE ledger_transactions
DROP CONSTRAINT ledger_transactions_contract_id_fkey;

ALTER TABLE ledger_transactions
    ADD CONSTRAINT ledger_transactions_contract_id_fkey
        FOREIGN KEY (contract_id) REFERENCES installment_contracts(id);