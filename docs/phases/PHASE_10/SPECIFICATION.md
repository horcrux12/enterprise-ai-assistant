# Phase 10 — Frontend development
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 09.

## Scope and decisions
Build apps/web-portal with Next.js App Router, TypeScript, Tailwind and shadcn/ui. Original enterprise UI; employee app behind auth, not public marketing site. Use local gateway integration and no credentials in browser bundle.

## Data and ownership
No frontend-owned business DB. BFF session using secure HttpOnly cookies and CSRF controls for state-changing routes; OIDC authorization code + PKCE, server-side token handling/refresh where needed. Error and loading states. Restricted pages noindex; accessible responsive UI.

## Interfaces and integration contract
Routes /login, /dashboard, /customers, /customers/[id], /chat, /documents, /workflows, /reviews. Consume existing APIs via BFF allowlisted routes, SSE streaming with cancellation, citations links resolve authorized document, no direct model key. Role-gated UX not a substitute for server enforcement.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
