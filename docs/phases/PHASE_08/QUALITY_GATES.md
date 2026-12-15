# Phase 08 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P08-02 boundary
- [ ] P08-01: Both compile; initialize/discover in isolated local transport; ADR records versions and transport.
- [ ] P08-02: Tool discovery exactly allowlisted tools; no SQL or write operation; stable schema.
- [ ] P08-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P08-04 boundary
- [ ] P08-03: Missing, wrong audience, forged or other-user token denied; service identity alone cannot bypass user scope.
- [ ] P08-04: Malformed server/tool response rejected; no endpoint SSRF; fallback cannot bypass access controls.
- [ ] P08-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P08-05 boundary
- [ ] P08-05: Discovery, authorized tool result, denied access, unavailable server and bounded calls proven.
- [ ] P08-05 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
