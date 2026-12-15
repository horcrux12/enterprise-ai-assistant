# Phase 03 — Security and API Gateway
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 02.

## Scope and decisions
Add Keycloak, Spring Security resource server and Spring Cloud Gateway; explicit authorization at both gateway and services. No trust in forwarded user headers. Employee-to-customer assignment model for object access; least privilege. No public exposure without this phase.

## Data and ownership
Keycloak realm nexa, public browser client authorization-code PKCE (Phase 10), backend service identities, roles ADMIN KNOWLEDGE_MANAGER CUSTOMER_SERVICE RELATIONSHIP_MANAGER RISK_ANALYST COMPLIANCE_OFFICER; customer-owned assignment table maps authenticated subject to customer_id (synthetic) with explicit scopes. Account/transaction resolve ownership via services; fail closed on upstream timeout. Service-to-service roles distinct from staff roles; propagate user authorization or deliberately scoped service identity, never unrestricted delegation.

## Interfaces and integration contract
Gateway routes /api/v1/customers, /accounts, /transactions; health management not public; JWT issuer/audience/expiry/signature verification, CORS allowlist, no wildcard origins with credentials, rate limits per authenticated subject, errors 401/403/429. ADMIN config not universal data bypass; compliance/risk access explicitly scoped via assignments; audit hooks only (audit service Phase 11).

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
