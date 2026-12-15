# Phase 01 Part 2 quality gates
Evidence must be actual command results, test reports and relevant diff inspection. A zero Maven exit alone is insufficient if tests were skipped or no matching tests ran. Keep test counts and skipped/unexecuted reasons. Do not weaken tests or coverage exclusions to pass. Required integration uses isolated PostgreSQL 16 Testcontainers, never development DB or H2.

## Stage versus phase verification
Tasks 04–06 may reach Verified at their explicit compile/mapping/review stage; their listed runtime checks are deferred in PROGRESS.md, not passed. Task 07 must discharge due checks (mapping, fresh migrations/sequence, wiring); task 11 discharges existing-row upgrade and concurrency. Deferred checks must be cleared before G5. No new deferrals without developer agreement. Missing Docker at a mandatory integration gate means Blocked.

| Gate | Trigger | Required evidence |
|---|---|---|
| G1 | End B01 / task 02 | Managed Lombok/annotation processing; domain tests and framework independence |
| G2 | End B02 / task 06 | Application tests and compile/mapping evidence; migration review, no edits to applied migrations; named deferred runtime checks recorded |
| G3 | End B03 / task 10 | 7 endpoints; task 07 due checks discharged; HTTP validation/errors and overlapping optimistic locking tested; bounded deterministic pagination |
| G4 | End B04 / task 13 | PostgreSQL ITs including upgrade with existing rows, concurrent sequence, rollback; ArchUnit, combined JaCoCo report, OpenAPI docs and schema verification |
| G5 | Task 14 | Full root Maven clean verify, all deferred checks passed, all phase requirements reviewed, local Actuator UP and API/Swagger smoke checks; no secrets or real data; documentation synced |

Apply each due gate at its trigger even in Task Mode; batch/phase runners reuse the same evidence, not duplicate builds. Individual task verification remains required. Suggested coverage goals (line coverage): domain 90%, application 85%, overall 80%. Report actual metrics and meaningful gaps; thresholds are advisory unless configured or explicitly agreed as hard gates. Do not mark phase complete with unresolved mandatory criteria.

## Commands (adapt to actual POM)
- Compile: `mvn -q -pl services/ms-customer -am compile`.
- Target unit/architecture test: `mvn -q -pl services/ms-customer -am test -Dtest=CustomerTest -Dsurefire.failIfNoSpecifiedTests=false` (confirm expected test executed).
- Unit suite: `mvn -q -pl services/ms-customer -am test`.
- Target IT (only after Failsafe is configured): `mvn -q -pl services/ms-customer -am verify -Dit.test=CustomerIT -Dfailsafe.failIfNoSpecifiedTests=false` (substitute actual class; inspect reports; do not use this in place of full required suite).
- Customer module integration suite: `mvn -q -pl services/ms-customer -am verify`.
- Final: `mvn clean verify` (includes test phase; no redundant clean test needed).
- Local smoke: run service with existing safe local config; check Actuator health and documented endpoints/Swagger; use synthetic records and avoid destructive operations. If local runtime is unavailable mark required smoke checks blocked.

When a task's listed verify can be targeted, select the narrowest suite that proves all its acceptance criteria; at G3/G4 ensure required integration coverage is current and run module verify if earlier results are not sufficient after changes. At G4 confirm OpenAPI endpoint/schema using real isolated runtime test or local smoke, not just a dependency declaration. Record report paths and actual test totals. On failure use FAILURE_RECOVERY.md.
