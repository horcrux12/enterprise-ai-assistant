# Phase 09 — AI agent workflows and human approval
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 08.

## Scope and decisions
Build bounded multi-step workflow combining RAG and MCP read-only banking tools for a synthetic customer analysis report. Human-in-the-loop approval applies to report review/release only; no loan decision, money movement or account modification by AI.

## Data and ownership
assistant_db workflow_runs(id,owner_sub,status,step_count,deadline,request_id), workflow_steps(run_id,step_key,status,attempt,source_refs,sanitized_result), approvals(run_id,reviewer_sub,decision,created_at,version), report drafts stored as sanitized structured JSON initially (optional report object later). State machine CREATED/RUNNING/AWAITING_APPROVAL/APPROVED/REJECTED/FAILED/CANCELLED; only authorized reviewer distinct from requester.

## Interfaces and integration contract
POST /api/v1/ai/workflows (202), GET /{id}, POST /{id}/cancel, POST /{id}/approve or reject (reviewer role, explicit permission); approval records immutable; optimistic locking/idempotency protects duplicate actions; budgets default max 8 steps, deadline 90s configured. No tool action on state transition beyond releasing report.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
