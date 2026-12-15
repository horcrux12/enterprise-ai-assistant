# Phase 05 — execution plan
Entry: 04. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P05-01, P05-02 | pgvector schema and fixture corpus; Extraction/chunking and embedding port | G1 |
| B02 | P05-03, P05-04 | Vector persistence and retrieval; RAG orchestration and citations | G2 |
| B03 | P05-05 | Retrieval evaluation and gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
