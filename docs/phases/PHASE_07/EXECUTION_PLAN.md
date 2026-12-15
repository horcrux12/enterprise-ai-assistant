# Phase 07 — execution plan
Entry: 06. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P07-01, P07-02, P07-03 | Tool schemas and execution port; Authorized banking tool adapters; Tool calling orchestration | G1 |
| B02 | P07-04 | Tool evidence and integration gate | G2 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
