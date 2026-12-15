# Phase 08 — execution plan
Entry: 07. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P08-01, P08-02 | MCP compatibility and transport; MCP banking server tools | G1 |
| B02 | P08-03, P08-04 | MCP authentication and delegation; MCP client selection and resilience | G2 |
| B03 | P08-05 | MCP end-to-end gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
