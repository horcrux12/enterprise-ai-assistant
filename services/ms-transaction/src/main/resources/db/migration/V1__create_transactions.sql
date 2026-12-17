CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    external_ref VARCHAR(64) NOT NULL UNIQUE,
    direction VARCHAR(16) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency CHAR(3) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    category VARCHAR(64) NOT NULL,
    CONSTRAINT transactions_direction_valid CHECK (direction IN ('CREDIT', 'DEBIT')),
    CONSTRAINT transactions_amount_positive CHECK (amount > 0),
    CONSTRAINT transactions_currency_format CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX transactions_account_occurred_id_idx ON transactions (account_id, occurred_at DESC, id ASC);
