# Phase 03 — execution plan
Entry: 02. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P03-01, P03-02 | Local identity foundation; Resource server authentication | G1 |
| B02 | P03-03, P03-04 | Object authorization policy; Gateway routing and limits | G2 |
| B03 | P03-05 | Security integration gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
