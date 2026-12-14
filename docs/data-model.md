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
