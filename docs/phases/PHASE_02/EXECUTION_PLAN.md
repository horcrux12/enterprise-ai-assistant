# Phase 02 — execution plan
Entry: 01.2. Tasks are sequential; gate at each batch boundary even in Task Mode. Use root generic execution rules.

| Batch | Ordered tasks | Scope | Gate |
|---|---|---|---|
| B01 | P02-01, P02-02 | Service scaffold and isolated databases; Account domain and use cases | G1 |
| B02 | P02-03, P02-04 | Account HTTP and customer client; Transaction query domain and storage | G2 |
| B03 | P02-05, P02-06 | Transaction API and upstream resilience; Synthetic dataset generator | G3 |
| B04 | P02-07 | Core integration and documentation | G4 |

Read only the next task. Final batch is the phase exit gate. No automatic scope expansion outside requested mode.
