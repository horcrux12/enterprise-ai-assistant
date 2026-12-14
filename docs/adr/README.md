# Architecture decision records

## ADR-001 — Lombok and records

**Status:** Accepted. **Context:** Entities need behavior and immutable data carriers need concise declarations. **Decision:** Use Lombok `@Getter` for domain entities, `@RequiredArgsConstructor` for injected classes, selective JPA annotations, and Java records for values and DTOs. **Alternatives considered:** Manual boilerplate everywhere; Lombok `@Data` everywhere. **Consequences:** Less boilerplate while domain validation remains explicit; annotation processing must be configured in Maven. In an interview, explain that code generation does not replace aggregate invariants.

## ADR-002 — Separate domain and persistence models

**Status:** Accepted. **Context:** JPA lifecycle and database mappings should not shape customer business behavior. **Decision:** Keep `Customer` independent of JPA and map explicitly to `CustomerJpaEntity`. **Alternatives considered:** A single JPA entity for all layers. **Consequences:** Mapping code is required, but use cases can be tested without Spring and HTTP never exposes persistence state. In an interview, show how a database schema change can remain inside the adapter.

## ADR-003 — Sequence-based customer numbers

**Status:** Accepted. **Context:** Concurrent registration needs unique, readable identifiers. **Decision:** Generate numbers from a PostgreSQL sequence and retain the database unique constraint. **Alternatives considered:** `COUNT(*) + 1`, a process-local counter, random identifiers. **Consequences:** Concurrent allocation is safe; rollbacks leave gaps. In an interview, describe why gaps are acceptable and why a sequence does not require table locks.

## ADR-004 — TransactionTemplate boundary

**Status:** Accepted. **Context:** A use case must commit or roll back as one operation while application code remains framework-independent. **Decision:** Wrap input ports with an infrastructure decorator using write and read-only `TransactionTemplate`s. **Alternatives considered:** `@Transactional` on application services or transaction logic in controllers. **Consequences:** Explicit boundaries and independent application tests; wiring adds one decorator. In an interview, trace registration through number allocation, insert, and commit.

## ADR-005 — Optimistic locking

**Status:** Accepted. **Context:** Concurrent edits must not silently overwrite each other. **Decision:** Require the client's version in `If-Match`, compare it in the use case, and rely on JPA `@Version` at flush for database races. **Alternatives considered:** Pessimistic row locks and last-write-wins. **Consequences:** Stale edits return 409 without holding long-lived locks; clients must retain ETags. In an interview, distinguish client staleness from simultaneous database updates.

## ADR-006 — API response envelope

**Status:** Accepted. **Context:** Clients need stable success and error shapes. **Decision:** Return a record envelope with `success`, `code`, `message`, `data`, and UTC timestamp. **Alternatives considered:** Ad hoc responses and raw exceptions. **Consequences:** Slight response overhead but predictable error handling. In an interview, explain that HTTP status still carries success or failure semantics.

## ADR-007 — Testing strategy

**Status:** Accepted. **Context:** Domain rules, wiring, migrations, concurrency, and API behavior fail in different ways. **Decision:** Run fast unit and ArchUnit tests in Surefire; run isolated PostgreSQL Testcontainers integration tests in Failsafe; collect JaCoCo coverage. **Alternatives considered:** H2-only integration tests or a shared local database. **Consequences:** `verify` needs Docker and takes longer, while `test` stays fast and database behavior is tested against PostgreSQL. In an interview, explain why sequence and locking tests need the real database.
