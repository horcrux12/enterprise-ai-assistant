# Phase 10 — execution plan
Entry: 09. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P10-01, P10-02 | Portal foundation and UI system; OIDC BFF and route protection | G1 |
| B02 | P10-03, P10-04, P10-05 | Banking dashboard and customer views; AI chat and streaming UI; Documents and workflow review | G2 |
| B03 | P10-06 | UX and portal gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
