CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    account_number VARCHAR(32) NOT NULL UNIQUE,
    customer_id UUID NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(16) NOT NULL,
    opened_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT accounts_number_format CHECK (account_number ~ '^ACCT-[0-9]{10}$'),
    CONSTRAINT accounts_currency_format CHECK (currency ~ '^[A-Z]{3}$'),
    CONSTRAINT accounts_status_valid CHECK (status IN ('OPEN', 'CLOSED'))
);

CREATE SEQUENCE account_number_seq AS BIGINT
    START WITH 1 INCREMENT BY 1 MINVALUE 1 MAXVALUE 9999999999 NO CYCLE;

CREATE INDEX accounts_customer_opened_id_idx ON accounts (customer_id, opened_at DESC, id ASC);
