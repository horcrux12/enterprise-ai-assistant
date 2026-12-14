# Customer database
Starter V1 defines customers(id UUID PK, customer_number varchar(32) unique not null, full_name varchar(150) not null, status varchar(16) check ACTIVE/INACTIVE, created_at timestamptz default current_timestamp). Inspect actual repository before migration.
Part 2 proposed additions: updated_at timestamptz backfilled from created_at; version bigint backfilled for existing rows; sequence bounded 1..9999999999, no cycle, initialize above highest valid existing CUST-10-digit number. Report incompatible legacy values; do not silently rewrite. Use new Flyway versions, preserve rows and unique constraint. Sequence gaps acceptable. Index only justified queries; stable ordering includes id.
```mermaid
erDiagram
 CUSTOMERS {
 UUID id PK
 VARCHAR customer_number UK
 VARCHAR full_name
 VARCHAR status
 TIMESTAMPTZ created_at
 TIMESTAMPTZ updated_at
 BIGINT version
 }
```
Future account.customer_id and transaction.account_id are logical references across service boundaries, not foreign keys.
