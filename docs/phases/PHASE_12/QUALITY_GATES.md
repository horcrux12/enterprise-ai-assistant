# Phase 12 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P12-02 boundary
- [ ] P12-01: Images build locally and run with env-config, health/restart behavior; no secrets in layers.
- [ ] P12-02: helm lint/template render; consistent service ports/probes/DB config; no public endpoint by default.
- [ ] P12-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P12-05 boundary
- [ ] P12-03: Pods ready and end-to-end demo succeeds; restart/rollback preserves data; no cloud provisioning.
- [ ] P12-04: Workflow syntax validated; local equivalent commands green; remote run status recorded only if user executes/authorizes.
- [ ] P12-05: Local stub contract proves extensibility; documentation lists required cloud steps and optional status, no cloud spend.
- [ ] P12-05 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P12-06 boundary
- [ ] P12-06: All phase gates verified and current; local deploy smoke, demo flows, docs and actual report complete; no secret/high-risk unresolved blocker.
- [ ] P12-06 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
