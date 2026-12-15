# Phase 02 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P02-02 boundary
- [ ] P02-01: Both modules compile and migrate on distinct isolated DBs; FK/joins across services absent.
- [ ] P02-02: Validated synthetic number; closed account cannot reopen or close twice; missing customer mapped 404, unavailable 503; no lost updates.
- [ ] P02-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P02-04 boundary
- [ ] P02-03: 201 Location and 200/400/404/409/503 tested; no retry of writes; customer DB never accessed.
- [ ] P02-04: Unique external refs; no floating money; stable pages, empty aggregates and date boundaries correct.
- [ ] P02-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P02-06 boundary
- [ ] P02-05: Unknown account/invalid ranges safe; authorization hooks for next phase, upstream outage 503; no cross-database join.
- [ ] P02-06: Same seed reproducible business keys, no dangling references or duplicates, no real PII, bounded batches; dry-run available.
- [ ] P02-06 required test evidence current; verify impacted tests from previous tasks; record results.

## G4 — P02-07 boundary
- [ ] P02-07: 7 customer APIs unchanged; account/transaction queries and upstream failures demonstrated; data generator instructions verified.
- [ ] P02-07 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
