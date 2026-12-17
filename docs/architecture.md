# Architecture

`ms-customer` is the Phase 01 reference service. Domain models have no Spring or JPA dependency. The application layer owns input and output ports. Infrastructure implements persistence, number generation, and transactions. Presentation maps HTTP data to application commands and results.

```mermaid
flowchart LR
  HTTP[Presentation REST] --> IN[Application input ports]
  IN --> APP[Application service]
  APP --> DOMAIN[Domain model]
  APP --> OUT[Application output ports]
  INFRA[Infrastructure adapters] -. implements .-> OUT
  INFRA --> PG[(Customer PostgreSQL database)]
  TX[Infrastructure transaction decorator] --> IN
```

The controller receives the transactional input-port implementation. The decorator executes each use case inside a `TransactionTemplate`; read operations use a read-only template. All persistence work for one use case shares the same transaction. The application service itself is framework-independent.

```mermaid
flowchart LR
  Request --> Decorator
  Decorator -->|write transaction| Service
  Service --> Generator
  Service --> Repository
  Generator --> Database[(PostgreSQL)]
  Repository --> Database
  Repository --> Service
  Service --> Decorator
  Decorator --> CommitOrRollback{Commit or rollback}
  CommitOrRollback --> Response
```

## Customer registration

```mermaid
sequenceDiagram
  participant C as Client
  participant P as REST controller
  participant T as Transaction decorator
  participant A as Application service
  participant G as Number generator
  participant R as Repository adapter
  C->>P: POST /api/v1/customers
  P->>T: register(command)
  T->>A: begin write transaction
  A->>G: next()
  G-->>A: CUST-0000000001
  A->>A: Customer.register()
  A->>R: create(customer)
  R-->>A: persisted customer
  A-->>T: result
  T-->>P: commit and result
  P-->>C: 201 + Location + ETag
```

## Customer profile update

```mermaid
sequenceDiagram
  participant C as Client
  participant P as REST controller
  participant T as Transaction decorator
  participant A as Application service
  participant R as Repository adapter
  C->>P: PATCH /customers/{id} + If-Match
  P->>T: update(command, expectedVersion)
  T->>A: begin write transaction
  A->>R: findById(id)
  R-->>A: customer + version
  A->>A: compare version; customer.rename()
  A->>R: update(customer)
  R->>R: JPA @Version check and flush
  R-->>A: saved customer
  A-->>T: result
  T-->>P: commit and result
  P-->>C: 200 + new ETag
```

Optimistic locking checks a version at write time and rejects stale updates. Pessimistic locking would hold database row locks while a client prepares a change, increasing contention for this low-contention profile workflow. The API also checks the client's `If-Match` version before applying domain behavior. No automatic retry overwrites a user's intended change.

Each service owns its database; future cross-service customer identifiers are logical references, never cross-database foreign keys. Authentication, authorization, and external exposure are deferred. See [Customer service](customer-service.md) for the customer status lifecycle diagram.

## Banking core services (Phase 02)

`ms-account` and `ms-transaction` follow the same Clean Architecture layer separation (`domain`, `application`, `infrastructure`, `presentation`), `TransactionTemplate` boundaries, and isolated PostgreSQL databases (`account_db`, `transaction_db`).

```mermaid
flowchart LR
  TXAPI[ms-transaction REST] -->|RestClient bounded timeout| ACCTAPI[ms-account REST]
  ACCTAPI -->|RestClient bounded timeout| CUSTAPI[ms-customer REST]
  CUSTAPI --> CUSTDB[(customer_db)]
  ACCTAPI --> ACCTDB[(account_db)]
  TXAPI --> TXDB[(transaction_db)]
```

- `ms-account` validates customer existence over HTTP (`CustomerLookupPort` -> `RestClientCustomerLookupAdapter`) with bounded connect/read timeouts and zero write retries, mapping missing customers to `404` and upstream outages to `503`.
- `ms-transaction` exposes read-only query and per-currency summary endpoints (`/api/v1/transactions/**`), checks account existence and currency consistency via `AccountLookupPort` (`RestClientAccountLookupAdapter`), and invokes `AccountAccessPolicy` as the Phase 03 authorization hook.
- Fixture writes in `ms-transaction` are restricted to `TransactionUseCases.importFixture` / `importFixtureBatch` and the developer-only `@Profile("local-fixture")` endpoint `/internal/fixtures/transactions/batch`.
