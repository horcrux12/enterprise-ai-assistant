# Decision register
Accepted design baseline, implementation unverified. Each row records context, decision, alternative and consequence.
| Context | Decision | Alternative | Consequence |
|---|---|---|---|
| Multiple services | Monorepo, independent deployables | Polyrepo | Shared tooling, independent runtime |
| Isolation | Database per service | Shared schema | Logical references, no cross-service FK |
| Domain purity | Separate JPA model and ports | Annotated domain | Mapping overhead, testability |
| Boilerplate | Lombok + records | Manual accessors | Compile-time dependency |
| Number uniqueness | PostgreSQL sequence | COUNT+1 | Safe concurrency, gaps |
| Transactions | Infrastructure TransactionTemplate | Application @Transactional | Framework-free use cases, explicit wiring |
| Concurrent writes | JPA optimistic locking | Pessimistic locking | Conflicts must be surfaced |
| API consistency | Versioned envelope | Raw DTO | Stable error contract |
| Testing | Unit + PostgreSQL Testcontainers + ArchUnit | H2 only | Docker required for integration |
| AI | Spring AI primary, authorized tools | Direct SQL | Controlled access |
| Ingestion | MinIO + metadata + Kafka/outbox | DB blobs | Object lifecycle compensation |
| Risk | Human approval, synthetic data | Autonomous decisions | Safer portfolio |
