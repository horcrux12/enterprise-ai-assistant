# Phase 09 — execution plan
Entry: 08. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P09-01, P09-02 | Workflow domain and state machine; Workflow persistence and restart | G1 |
| B02 | P09-03, P09-04 | Bounded agent orchestration; Approval and report APIs | G2 |
| B03 | P09-05 | Agent workflow gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
