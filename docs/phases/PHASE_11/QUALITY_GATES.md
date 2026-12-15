# Phase 11 — quality gates

All checks are mandatory unless explicitly optional in the phase spec. Actual evidence required; missing tools/infrastructure = Blocked. Perform at task/batch boundary; reuse current valid results rather than redundant runs. See docs/execution/QUALITY_GATES.md for common verification rules.

## G1 — P11-02 boundary
- [ ] P11-01: Unique event IDs, no update/delete public route; unauthorized audit query denied; metadata sanitized.
- [ ] P11-02: No audit loss on tested retry/duplicate; correlation actor/action/outcome; no sensitive payload logged.
- [ ] P11-02 required test evidence current; verify impacted tests from previous tasks; record results.

## G2 — P11-04 boundary
- [ ] P11-03: Trace follows gateway→services/tool, metrics visible, sensitive fields excluded, management endpoints private.
- [ ] P11-04: Outage degrades safely, no stale permissions or cross-user cache leaks, bounded queues and timeouts.
- [ ] P11-04 required test evidence current; verify impacted tests from previous tasks; record results.

## G3 — P11-06 boundary
- [ ] P11-05: No unresolved critical/high findings without explicit owner decision; no real data, no credential leak, direct service auth intact.
- [ ] P11-06: At least 30 eval scenarios, unauthorized tool/data exposure zero, citation validity 100% controlled tests; report throughput, p95/error rate and bottlenecks (suggest <1% unexpected errors; no invented production SLO).
- [ ] P11-06 required test evidence current; verify impacted tests from previous tasks; record results.

## G4 — P11-07 boundary
- [ ] P11-07: All mandatory local gates green; backup restore verified on synthetic DB, known risks documented; not certified production-ready.
- [ ] P11-07 required test evidence current; verify impacted tests from previous tasks; record results.

## Final phase gate (last G above)
- [ ] All task checklists and batch gates satisfied; all required deferred checks cleared (none implicitly allowed).
- [ ] Prior phase contracts preserved and regressions resolved; module/full project tests as specified in final task.
- [ ] Update architecture/API/ERD/README as applicable and local run instructions.
- [ ] Record environment limitations, optional cloud status, actual evidence and next phase readiness.
