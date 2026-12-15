# Phase 04 — LLM and Spring AI integration
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 03.

## Scope and decisions
Add ms-ai-assistant, Spring AI as primary framework. Chat via provider port, OpenAI API optional cloud and Ollama optional local inference; deterministic stub for mandatory offline tests. No RAG, agent tools or credit decision yet. Secure conversations by subject.

## Data and ownership
assistant_db: conversations(id, owner_sub, title, created_at), messages(id, conversation_id local FK, role, content, status, created_at, request_id), request_id scoped unique, usage metadata no raw sensitive logs. Limits: input 4000 chars, bounded history/token budget, deadlines, model config allowlist. Synthetic data only; cloud opt-in.

## Interfaces and integration contract
POST /api/v1/ai/conversations, GET list and /{id}/messages, POST /{id}/messages (sync), POST /{id}/stream (SSE); event types delta, done, error; validate structured result schema. Auth via gateway and resource server; no client-supplied owner; 429/503/timeouts safely surfaced.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
