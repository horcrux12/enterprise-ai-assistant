# Phase 01.1 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P01-01-02 boundary
- [ ] P01-01-01: Java 21 effective Maven build, ms-customer module registered, no credentials tracked.
- [ ] P01-01-02: PostgreSQL healthy; V1 history and customers schema exist; no destructive change.
- [ ] P01-01-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P01-01-03 boundary
- [ ] P01-01-03: Build and /actuator/health UP; safe local scope documented.
- [ ] P01-01-03 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
