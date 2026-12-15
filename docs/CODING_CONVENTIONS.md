# Coding conventions
## Domain/application
Rich domain model, explicit register/restore/rename/deactivate/reactivate; no public setters. Lombok @Getter, @RequiredArgsConstructor; Java records for value objects and DTOs. No Spring/JPA/HTTP dependencies. Clock injected for UTC time. Application ports own repository and pagination contracts; Optional for single lookup. No unnecessary interfaces or generic base classes.
## Persistence/transactions
Separate JPA entity and mapper. Selective @Getter/@Builder/@AllArgsConstructor/protected @NoArgsConstructor; avoid @Data and indiscriminate equality/toString. Preserve version on mapping; nullable Long @Version for new entity detection if appropriate. Use TransactionTemplate at use-case boundary, read-only for reads where appropriate. Never swallow rollback exceptions. Flyway new migrations only; no schema reset. Hibernate validate, open-in-view false.
## API/logging
Thin controllers, Jakarta validation, stable error codes, no raw SQL/stack traces. Parameterized SLF4J logs, @Slf4j when needed; no names, credentials or tokens in logs. Use allowlisted sort/filter and bounded pagination.
## Testing
JUnit/Mockito for domain/application; ArchUnit for dependencies; Testcontainers PostgreSQL 16, MockMvc for integration. No H2 or development DB. Surefire *Test, Failsafe *IT. Bounded concurrency tests with latches/barriers, separate transactions. JaCoCo combined coverage; meaningful behavior over getter tests. Run targeted tests first; task and batch integration gates still require their specified checks. Run full root verify at the phase gate.
## Efficiency
Read only task references; targeted rg and Maven -q. Report short summaries, exact failed commands and blockers. Do not reread entire repo or run full builds repeatedly. Never sacrifice correctness/security.
