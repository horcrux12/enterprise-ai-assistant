# Project progress — v3
Template: merge, do not overwrite existing live progress. All rows below represent unverified planning defaults; developer reported Part 1 running, but actual evidence must be reconciled. Preserve existing Part 2 history and former Part 3 blocker as superseded if applicable.

| Phase | Status | Final gate evidence |
|---|---|---|
| 01.1 | Verified | [Foundation ledger](phases/PHASE_01_1/PROGRESS.md) |
| 01.2 | Verified | G1–G5 passed; mvn clean verify (21 unit + 9 IT), JaCoCo 93.45% (214/229), local Actuator UP & Swagger smoke passed |
| 02 | Verified | [Phase 02 ledger](phases/PHASE_02/PROGRESS.md) — G1–G4 passed; `mvn clean verify` (59 Surefire, 18 Failsafe), Compose smoke & JaCoCo (93.45% / 89.61% / 90.61%). Follow-up verified the `ms-account` `.env` import and 21 unit tests. |
| 03 | Pending | — |
| 04 | Pending | — |
| 05 | Pending | — |
| 06 | Pending | — |
| 07 | Pending | — |
| 08 | Pending | — |
| 09 | Pending | — |
| 10 | Pending | — |
| 11 | Pending | — |
| 12 | Pending | — |

Single source for each task is its registered progress ledger (Part 2 below; other phases in docs/phases/). Phase-level rows summarize final gates only. Status: Pending, In progress, Verified, Blocked. Project complete only when all 13 roadmap units verified. Checklists are evidence-backed views; when in doubt revert to unverified status.

# Phase 01 Part 2 — legacy-compatible task ledger
Part 01.1 verified. Part 01.2 reconciliation is recorded below.

| Task | Scope | Effort | Status | Evidence |
|---|---|---|---|---|
| P01-02-01 | Lombok and Maven | Low | Verified | Managed Lombok processor, generated constructor (javap), compile exit 0. |
| P01-02-02 | Domain model | Low | Verified | Host mvn -q -pl services/ms-customer -am test passed (17, including 5 domain tests); no framework imports. Sandbox Mockito attach failed; host retry succeeded. |
| P01-02-03 | Application ports and registration | Medium | Verified | Seven CustomerServiceTest cases passed, including fixed-clock registration with mocked ports. Existing RegisterCustomerUseCase provides the creation port; version retained by the customer aggregate. No Spring/JPA imports. |
| P01-02-04 | JPA persistence adapter | Medium | Verified | Mapper and entity reviewed: new entities have a null Long version, restore forwards version and both timestamps. CustomerIntegrationIT registration, lookups, lifecycle and stale writes passed in the current full build. Formal runtime check due at task 07. |
| P01-02-05 | Flyway and number generator | Medium | Verified | Ordinary and exhausted upgrades passed on PostgreSQL 16. See evidence below. |
| P01-02-06 | Transaction wiring | Medium | Verified | UTC Clock and transaction templates reviewed; writes enclose registration, reads marked read-only. Unchanged module verify: 17 unit and 8 integration tests passed. G2 passed. |
| P01-02-07 | Registration API | Low | Verified | CustomerIntegrationIT verified 201, Location, persisted GET by ID and number, malformed and invalid registration 400 on a fresh PostgreSQL 16 container. Task 04–06 runtime checks due here passed. |
| P01-02-08 | Remaining customer APIs | Medium | Verified | Full module verify passed (17 unit, 9 integration). Added equal-name pagination test for ascending UUID tie-break across pages. Kept documented data.customers and accepted ETag contract. |
| P01-02-09 | Optimistic locking | High | Verified | CustomerIntegrationIT passed (7 tests); two distinct transactions both read the original version before writing, only one committed. Existing HTTP stale-token test verified 409. |
| P01-02-10 | Global exception handling | Low | Verified | 21 Surefire tests passed including 4 MockMvc exception cases. PostgreSQL integration previously verified 400/404/409 responses, seven endpoints, bounded ordering and overlapping writes. G3 passed. |
| P01-02-11 | Integration and concurrency testing | Medium | Verified | Full reactor verify passed, 21 unit and 9 IT, zero skipped. Eight concurrent registrations persisted distinct numbers; separate-transaction rollback, V1 ordinary and exhausted upgrades passed. Task 05 deferrals discharged. |
| P01-02-12 | ArchUnit and JaCoCo | Medium | Verified | Three ArchUnit tests passed. Combined JaCoCo sessions include unit and ITs; line coverage 214/229 overall (93.4%), 45/45 domain, 44/44 application. See target/site/jacoco. |
| P01-02-13 | Swagger and documentation | Low | Verified | OpenAPI @Tag/@ApiResponses, /v3/api-docs & /swagger-ui/index.html verified in CustomerIntegrationIT; 21 unit + 9 IT passed; JaCoCo 93.48% (215/230). G4 passed. |
| P01-02-14 | Final architecture review | High | Verified | Architecture/diff/secret review clean; mvn -q clean verify (21 unit + 9 IT, 0 skips) and local Actuator UP, /v3/api-docs, /swagger-ui/index.html, and /api/v1/customers smoke passed. G5 passed. |

Status values: Pending, In progress, Verified, Blocked. Verified means the task's own stage acceptance is met, not that the phase has passed. Explicitly deferred checks (tasks 04–06 only) must be tracked separately and discharged at their named gate; see phases/PHASE_01_2/QUALITY_GATES.md. Never label unrun checks as passed. Update the table in place with short evidence links to the log below. Preserve prior evidence and actual local status when merging this kit.

## Deferred checks
| Origin | Required runtime evidence | Due | Status |
|---|---|---|---|
| P01-02-04 | JPA mapping against real PostgreSQL | P01-02-07 | Verified |
| P01-02-05 | Fresh migration and sequence usage | P01-02-07 | Verified |
| P01-02-05 | Migration with existing rows, uniqueness/sequence under concurrency | P01-02-11 | Verified |
| P01-02-06 | Transaction wiring/registration persistence | P01-02-07 | Verified |

## Evidence log (append or link bounded records)
- Task / gate:
- UTC date/time, revision or working-tree fingerprint:
- Changed paths:
- Commands, exit codes, test counts, passed/failed/skipped/unexecuted:
- Deferred checks or coverage gaps:
- Blocker / next action:

Phase gate status: Verified. G1–G5 passed; all 14 tasks and 4 deferred checks verified. See execution/HANDOFF.md for current session scope and next action.

Historical scope note: the former Part 3 intake blocker is superseded by the registered project scope.

- 2026-12-16 07:59 UTC, HEAD 86f4e9d, P01-02-05: executed unchanged V1 SQL, inserted synthetic CUST-9999999999, then executed unchanged V2 SQL on disposable postgres:16 with tmpfs and no external network. psql exited 3: setval(10000000000) exceeds sequence maximum 9999999999. The ordinary upgrade from 42 passed in CustomerMigrationIT. Existing V2 is applied; a later migration cannot execute before this failure. No migrations or customer rows in the development database were modified.

- 2026-12-16 08:13 UTC, 86f4e9d, P01-02-05: module mvn -q -f services/ms-customer/pom.xml verify exited 0 (17 Surefire, 8 Failsafe, zero failures/errors/skips). ExhaustedCustomerMigrationIT verified the guarded SQL, Flyway 11.7.2 recording and validation, schema dump parity, application restart, read/update and registration rejection on isolated PostgreSQL 16. CustomerMigrationIT verified the ordinary V1 upgrade. Reports: services/ms-customer/target/{surefire,failsafe}-reports. SQL executed via JDBC and Flyway via Java API; standalone CLI procedure documented. Development database untouched.

- 2026-12-16 22:22 UTC, HEAD 86f4e9d (dirty working tree: 13 modified files + ops/, ExhaustedCustomerMigrationIT.java, presentation/CustomerErrorResponseTest.java), P01-02-13 / G4: added @Tag and complete @ApiResponses (400/503) in CustomerController.java, expanded OpenAPI/Swagger UI checks in CustomerIntegrationIT.java, tidied docs/api-contract.md and linked lifecycle diagram in docs/architecture.md. Sandbox `mvn -q -pl services/ms-customer -am test` exited 0 (21 Surefire tests: 7 CustomerServiceTest, 3 ArchitectureTest, 5 CustomerTest, 2 PostgresCustomerNumberGeneratorTest, 4 CustomerErrorResponseTest; 0 failures/errors/skipped). `mvn -q -pl services/ms-customer -am verify` (sandbox and host) exited 1 on all 3 IT classes (CustomerIntegrationIT, CustomerMigrationIT, ExhaustedCustomerMigrationIT) because `docker` service is `inactive` and `/var/run/docker.sock` is absent (`Could not find a valid Docker environment`). Unexecuted/stale post-edit: Failsafe ITs, combined JaCoCo report regeneration, and P01-02-14 / G5 (`mvn clean verify` + local Actuator/Swagger smoke). Blocker: start Docker daemon on host, then resume at P01-02-13 / G4.

- 2026-12-16 22:24 UTC, HEAD 86f4e9d, P01-02-13 / G4: Docker active on host; `mvn -q -pl services/ms-customer -am verify` exited 0 (21 Surefire, 9 Failsafe including CustomerIntegrationIT 7, CustomerMigrationIT 1, ExhaustedCustomerMigrationIT 1; 0 failures/errors/skipped). Verified `/v3/api-docs` (all 7 paths and CustomerResponse/CustomerListResponse/PaginationResponse schemas) and `/swagger-ui/index.html` 200 OK. Combined JaCoCo line coverage: 215/230 overall (93.48%), 45/45 domain (100.0%), 44/44 application (100.0%) in `services/ms-customer/target/site/jacoco/jacoco.xml`. G4 passed. Next: P01-02-14 / G5.

- 2026-12-16 23:08 UTC, HEAD 86f4e9d, P01-02-14 / G5: Reviewed scoped diff, `git diff --check` (0 issues), secrets/synthetic-data compliance, and phase acceptance against `docs/PHASE_01_PART_2.md`. Host `mvn -q clean verify` exited 0 (21 Surefire, 9 Failsafe, 0 failures/errors/skipped; reports: `services/ms-customer/target/{surefire,failsafe}-reports`). Combined JaCoCo line coverage: 214/229 overall (93.45%) in `services/ms-customer/target/site/jacoco/jacoco.xml`. Local smoke against loopback `customer_db` (Flyway V1/V2 already applied, 0 rows) with packaged JAR bound to `127.0.0.1:8081` returned HTTP 200 on `/actuator/health` (`{"status":"UP"}`), `/v3/api-docs`, `/swagger-ui/index.html`, and `/api/v1/customers`; process stopped cleanly. G5 passed; Phase 01.2 verified. Advancing to Phase 02 / P02-01.
