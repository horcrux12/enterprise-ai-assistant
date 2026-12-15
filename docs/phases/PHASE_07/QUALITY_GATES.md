# Phase 07 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P07-03 boundary
- [ ] P07-01: Unknown tools/extra or invalid args rejected, model cannot select arbitrary URL/SQL.
- [ ] P07-02: Direct and model-requested tool enforce same object authorization; tool results never include unnecessary identifiers/PII.
- [ ] P07-03: Prompt injection cannot invoke unregistered tools or elevate role; loop cap enforced.
- [ ] P07-03 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P07-04 boundary
- [ ] P07-04: Authorized summary matches database aggregate; unauthorized answer reveals no facts; audit metadata links request/tool.
- [ ] P07-04 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
