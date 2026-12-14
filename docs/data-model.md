# Conceptual ERD (future services)
```mermaid
erDiagram
 CUSTOMER ||--o{ ACCOUNT : logical_reference
 ACCOUNT ||--o{ TRANSACTION : logical_reference
 CUSTOMER { uuid id PK
 string customer_number UK
 string full_name
 string status }
 ACCOUNT { uuid id PK
 uuid customer_id
 string account_number UK
 string currency }
 TRANSACTION { uuid id PK
 uuid account_id
 decimal amount
 string direction
 datetime occurred_at }
```
Relationships are logical across service boundaries, not physical foreign keys. Only customer migration is implemented in this starter.
