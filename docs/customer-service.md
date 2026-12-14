# Customer service

The service implements seven use cases: register, get by ID, get by number, list, rename, deactivate, and reactivate. The domain entity protects the immutable ID and customer number, normalizes names, and permits only valid status transitions.

```mermaid
stateDiagram-v2
  [*] --> ACTIVE: register
  ACTIVE --> INACTIVE: deactivate
  INACTIVE --> ACTIVE: reactivate
```

Repeated deactivation or reactivation returns `CUSTOMER_STATE_CONFLICT`. Physical deletion is unavailable. All examples and tests use synthetic data.

The `CustomerService` implements the input ports and depends on the repository and number-generator output ports. `CustomerPersistenceAdapter` and `PostgresCustomerNumberGenerator` implement those dependencies. `TransactionalCustomerUseCases` wraps each use case in a database transaction. JPA entities and HTTP DTOs remain separate from the domain entity.

See [API contract](api-contract.md) for endpoints, `If-Match` usage, pagination, and errors.
