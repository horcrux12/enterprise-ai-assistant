# Phase 04 — execution plan
Entry: 03. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P04-01, P04-02 | Assistant module and provider port; OpenAI and optional Ollama adapters | G1 |
| B02 | P04-03, P04-04, P04-05 | Conversation persistence and access; Chat and structured output; SSE streaming and cancellation | G2 |
| B03 | P04-06 | LLM integration gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
