# Customer database design

Only `ms-customer` owns this schema. V1 creates `customers`. V2 adds `updated_at`, optimistic `version`, a customer-number sequence, a format constraint for new or updated rows, and an ordering index. Applied migrations are never edited. V2 backfills `updated_at` from `created_at` and initializes the sequence above the highest existing valid customer number, preserving existing rows. Existing malformed numbers are not retroactively rejected by the `NOT VALID` format constraint.

```mermaid
erDiagram
  CUSTOMERS {
    uuid id PK
    varchar customer_number UK
    varchar full_name
    varchar status
    timestamptz created_at
    timestamptz updated_at
    bigint version
  }
```

The primary key and unique constraint already provide indexes for ID and customer number lookup. `customers_created_at_id_idx` supports the default descending creation-time listing with deterministic ID tie-breaking. Other sorts are allowed but do not have dedicated indexes until query volume justifies them. Pagination is always bounded to 100 rows.

Customer numbers come from PostgreSQL `customer_number_seq`, formatted with `Locale.ROOT` as `CUST-` plus ten digits. Sequence gaps after rollback are expected. The sequence is capped at 9,999,999,999. The V1 unique constraint remains the final defense against duplicates. Timestamps use PostgreSQL `TIMESTAMPTZ` and Java `Instant` in UTC.

For a V1 database that already contains `CUST-9999999999`, follow the [exhausted-number upgrade procedure](../services/ms-customer/ops/exhausted-v1/README.md) before starting a V2 application. Existing customers remain accessible and the number generator reports exhaustion on subsequent registrations.

## Account database design (`account_db`)

Only `ms-account` owns `account_db`. `customer_id` is a logical UUID reference to `ms-customer` with zero foreign keys across databases. `account_number` is allocated from `account_number_seq` (`ACCT-` plus ten digits), `currency` is enforced as 3 uppercase letters, `status` is `OPEN` or `CLOSED`, and `version` provides JPA optimistic locking.

```mermaid
erDiagram
  ACCOUNTS {
    uuid id PK
    varchar account_number UK
    uuid customer_id
    char currency
    varchar status
    timestamptz opened_at
    timestamptz updated_at
    bigint version
  }
```

Index `accounts_customer_opened_id_idx (customer_id, opened_at DESC, id ASC)` supports deterministic customer account listings.

## Transaction database design (`transaction_db`)

Only `ms-transaction` owns `transaction_db`. `account_id` is a logical UUID reference to `ms-account` with zero cross-service foreign keys. Rows are immutable once inserted. `external_ref` is globally unique for idempotent fixture imports, `amount` uses exact `NUMERIC(19,2)` (`> 0`), and `occurred_at` uses UTC `TIMESTAMPTZ`.

```mermaid
erDiagram
  TRANSACTIONS {
    uuid id PK
    uuid account_id
    varchar external_ref UK
    varchar direction
    numeric amount
    char currency
    timestamptz occurred_at
    varchar category
  }
```

Index `transactions_account_occurred_id_idx (account_id, occurred_at DESC, id ASC)` supports bounded half-open `[from, to)` queries and deterministic UUID tie-breaking.
