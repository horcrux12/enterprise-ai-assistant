# Phase 07 — AI tool calling
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 06.

## Scope and decisions
Integrate read-only banking tools in ms-ai-assistant via Spring AI tool calling; model requests tools, application validates name/arguments/identity and executes authorized service calls. No MCP yet, no writes, no raw SQL.

## Data and ownership
Tool invocation audit metadata: correlation/request ID, subject, tool name, sanitized result category, duration; never store raw financial records in model traces. Reuse existing service ownership and authorization.

## Interfaces and integration contract
Tools get_customer(customerId), list_accounts(customerId,page,size), get_transaction_summary(accountId,from,to). Closed schema/allowlist, bounded dates/pages/results, timeout and max 5 tool calls per request; server derives identity; outputs masked/minimized before model. Return safe failure without revealing inaccessible IDs.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
