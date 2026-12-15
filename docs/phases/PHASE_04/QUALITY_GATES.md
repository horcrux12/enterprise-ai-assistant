# Phase 04 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P04-02 boundary
- [ ] P04-01: Domain/application independent of provider; fake test profile cannot be mistaken for real production inference.
- [ ] P04-02: Stub HTTP provider verifies request/response/error mapping; real calls require explicit opt-in and credentials; document local model setup.
- [ ] P04-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P04-05 boundary
- [ ] P04-03: Message ordering stable, limits enforced, concurrent duplicate request not double persisted; owner controls all reads.
- [ ] P04-04: Malformed model output rejected/handled, no unsafe direct SQL or action; fake model deterministic.
- [ ] P04-05: Success and upstream failure terminal semantics; no duplicate final messages; bounded buffers.
- [ ] P04-05 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P04-06 boundary
- [ ] P04-06: Local deterministic end-to-end and contract adapter tests pass; actual provider status explicitly recorded (optional).
- [ ] P04-06 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
