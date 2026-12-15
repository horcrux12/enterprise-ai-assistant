# Phase 06 — execution plan
Entry: 05. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P06-01, P06-02 | Infrastructure and storage adapter; Document metadata, version and upload | G1 |
| B02 | P06-03, P06-04, P06-05 | Transactional outbox and publishing; Ingestion consumer and extraction; Status lifecycle, ACL and retry/DLQ | G2 |
| B03 | P06-06 | Ingestion integration gate | G3 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
