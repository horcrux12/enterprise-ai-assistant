# Common quality gates
Per-phase gate files in PHASE_INDEX.md are authoritative for required evidence. Rule: actual command exit + intended test counts/smoke assertions + scoped diff. No zero-test false positives, skipped tests as passes, weakening tests or removing required coverage. Required infrastructure missing = Blocked. Optional cloud/provider/remote CI checks explicitly separately reported (Not run / Passed / Failed), never implicitly mandatory or auto-executed.

- Run targeted unit/contract tests per task; execute integration tests at due gates. Use isolated PostgreSQL/Testcontainers and other disposable infra, not development data for tests. Required local smoke uses only synthetic records and safe local environment.
- Java commands: mvn -q -pl <actual-module-path> -am test; targeted -Dtest=ActualTest -Dsurefire.failIfNoSpecifiedTests=false; integration mvn -q -pl <actual-module-path> -am verify; -Dit.test=ActualIT only with correctly configured Failsafe. Inspect reports for actual classes/counts. Final gate mvn clean verify where prescribed (no duplicate clean test).
- Frontend: use actual package manager/lockfile, scripts for lint, typecheck, test, E2E, build. Add reproducible scripts if absent. Check access/error and responsive behavior with local fixtures. Deployment: render/lint charts and smoke approved local cluster only.
- Keep prior domain/application/overall coverage recommendations 90/85/80% advisory unless explicitly agreed/enforced; report true metrics and meaningful gaps.
- For Phase 01.2 only, preserve named deferred runtime checks and G1–G5 in docs/phases/PHASE_01_2/QUALITY_GATES.md and docs/PROGRESS.md. No implicit deferrals elsewhere. P01-02/G5 must pass before 02.
- At each phase gate verify all task-specific checklist items, regression of impacted contracts, security/secret/migration checks and documentation. Record scope and evidence with UTC timestamp and revision/diff fingerprint. Reopen stale evidence after changes. Project gate is Phase 12 final gate plus all preceding phases current.

Never mark mandatory blocked evidence verified. No hardcoding fabricated results. Do not overwrite locally recorded progress when updating kit.
