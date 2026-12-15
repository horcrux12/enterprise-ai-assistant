# Phase 05 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P05-02 boundary
- [ ] P05-01: DB extension installed in isolated instance; deterministic fixtures with ACL/version, compatible vectors only.
- [ ] P05-02: No empty chunks; same content produces stable chunk keys; bounded batches and explicit model mismatch error.
- [ ] P05-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P05-04 boundary
- [ ] P05-03: Authorized topK only, no leaked restricted chunk even if nearest; repeat import idempotent.
- [ ] P05-04: Model cannot fabricate accepted citations or override authorization; no result → evidence-limited reply.
- [ ] P05-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P05-05 boundary
- [ ] P05-05: At least 20 synthetic labeled queries; target recall@5 >=0.8, citation validity 100% on controlled corpus, unauthorized retrieval zero; report failures.
- [ ] P05-05 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
