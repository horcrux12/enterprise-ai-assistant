# Phase 10 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P10-02 boundary
- [ ] P10-01: Build/typecheck/lint pass, keyboard navigation and mobile layout; no proprietary copied design.
- [ ] P10-02: No access tokens in localStorage or client bundle; invalid session redirects; CSRF and open redirect blocked; backend 401/403 handled.
- [ ] P10-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P10-05 boundary
- [ ] P10-03: Only scoped records, correct aggregate/list values and accessible table; no unsupported financial actions.
- [ ] P10-04: No raw HTML injection; terminal state correct, cancel aborts request; denied citation shows safe error.
- [ ] P10-05: Upload validation and status transitions visible; role-gated review, duplicate approve prevented; reads remain server-validated.
- [ ] P10-05 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P10-06 boundary
- [ ] P10-06: Production build passes, key end-to-end workflows pass at desktop/mobile sizes; no secrets in build.
- [ ] P10-06 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
