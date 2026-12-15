# Phase 03 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P03-02 boundary
- [ ] P03-01: Token issuance works; no credentials in repo; expiration and audience configured.
- [ ] P03-02: No token/expired/wrong audience rejected 401; valid but insufficient role 403; direct service access checked.
- [ ] P03-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P03-04 boundary
- [ ] P03-03: Cross-user lookup/list/summary denied or empty intentionally; no IDOR; missing ownership/upstream outage fail closed.
- [ ] P03-04: Routes preserve auth; 401/403/429 safe; direct service equivalent, no token logging.
- [ ] P03-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P03-05 boundary
- [ ] P03-05: Authorized employee succeeds and unauthorized user cannot read/modify another customer; API health protected; no secret or public exposure.
- [ ] P03-05 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
