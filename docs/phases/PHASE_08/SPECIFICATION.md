# Phase 08 — Model Context Protocol
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 07.

## Scope and decisions
Introduce ms-banking-mcp server and MCP client adapter in assistant. Expose the same read-only capability contracts; use compatible Spring AI/MCP SDK and documented transport supported by installed version. No unrestricted dynamic tools.

## Data and ownership
MCP server stateless for tools; internal service identity and authenticated end-user delegation policy, explicit per-request audience/scope validation, no trusting unverified headers. Tool registry names/arguments remain as Phase 07; no shared business DB.

## Interfaces and integration contract
MCP initialize/discovery and tool call over supported local internal transport (prefer Streamable HTTP if supported; select compatible transport and record ADR). Client allowlists trusted server and tool schemas; timeout/cancellation; tool result mapping identical to local path. No arbitrary server URLs or network access chosen by model.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
