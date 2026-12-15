# Phase 05 — RAG and Vector Database
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 04.

## Scope and decisions
Add ms-knowledge with pgvector; initial ingestion is a local synthetic fixture importer only (full document lifecycle Phase 06). RAG retrieval must enforce permissions before similarity ranking and link citations to actual chunks. No external arbitrary document uploads yet.

## Data and ownership
knowledge_db: source_documents(id, document_version, title, visibility/ACL, checksum), chunks(id, document_id local FK, chunk_index, content, embedding VECTOR(d), model_id, metadata), unique(doc/version/index); dimensions from chosen embedding config fixed per collection; no mixing incompatible model/dimensions; HNSW only after measured need.

## Interfaces and integration contract
Internal indexing adapter and POST /internal/v1/knowledge/search {query,topK} bounded 1–20, response chunk IDs, score, title/version, excerpt; trusted caller subject scope not arbitrary user header. Assistant RAG answers include citations derived from result IDs or abstain if no grounded evidence. Synthetic initial SOP corpus includes examples and expected answers.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
