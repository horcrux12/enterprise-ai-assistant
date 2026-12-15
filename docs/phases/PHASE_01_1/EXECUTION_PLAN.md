# Phase 01.1 — execution plan
Entry: initial repository inspection. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P01-01-01, P01-01-02 | Repository and build; Local database and migrations | G1 |
| B02 | P01-01-03 | Foundation smoke and handoff | G2 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
