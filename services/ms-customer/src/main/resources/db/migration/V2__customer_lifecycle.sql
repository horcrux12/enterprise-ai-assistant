ALTER TABLE customers
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

UPDATE customers SET updated_at = created_at WHERE updated_at IS NULL;
ALTER TABLE customers ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE customers ADD CONSTRAINT customers_number_format
    CHECK (customer_number ~ '^CUST-[0-9]{10}$') NOT VALID;

CREATE SEQUENCE customer_number_seq AS BIGINT
    START WITH 1 INCREMENT BY 1 MINVALUE 1 MAXVALUE 9999999999 NO CYCLE;

SELECT setval('customer_number_seq',
    COALESCE((SELECT MAX(SUBSTRING(customer_number FROM 6)::BIGINT)
              FROM customers WHERE customer_number ~ '^CUST-[0-9]{10}$'), 0) + 1,
    FALSE);

CREATE INDEX customers_created_at_id_idx ON customers (created_at DESC, id ASC);
