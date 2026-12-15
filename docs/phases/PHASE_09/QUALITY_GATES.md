# Phase 09 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P09-02 boundary
- [ ] P09-01: Invalid/repeated transitions rejected; requester cannot self-approve; cancellation terminal.
- [ ] P09-02: Restart after step completion does not duplicate step; concurrency conflict surfaced; deadline and cancellation respected.
- [ ] P09-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P09-04 boundary
- [ ] P09-03: Report uses authorized factual sources, budget stops malicious model, unsupported claims labeled uncertain.
- [ ] P09-04: Unauthorized review denied, one explicit approval action transitions once; no credit decision or side-effect mutation.
- [ ] P09-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P09-05 boundary
- [ ] P09-05: End-to-end synthetic report released only after authorized approval; raw source data not exposed beyond scope.
- [ ] P09-05 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
