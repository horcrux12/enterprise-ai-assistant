# Phase 06 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P06-02 boundary
- [ ] P06-01: Upload/download roundtrip and private access; no hardcoded root secrets; integration tests isolated.
- [ ] P06-02: Reject oversize/bad type/traversal; no public ACL; failure after object write tracked/cleaned without deleting unrelated files.
- [ ] P06-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P06-05 boundary
- [ ] P06-03: Rollback no event; crash after publish tolerates duplicate, failed send retained; no unbounded busy loop.
- [ ] P06-04: Duplicate event no duplicate chunks; partial embedding failure not activated; invalid content safe, version ordering protected.
- [ ] P06-05: End-to-end status reaches INDEXED or FAILED, repeated replay safe, revoked or obsolete chunks excluded, audit-safe replay.
- [ ] P06-05 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P06-06 boundary
- [ ] P06-06: 202 returns before indexing; correct citation source/version, authorized download and denied cross-user read; orphan recovery tested.
- [ ] P06-06 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
