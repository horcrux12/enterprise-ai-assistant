# Phase 02 — Banking core services
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 01.2.

## Scope and decisions
Add independently deployable ms-account and ms-transaction; reuse customer architecture. Synthetic read model and account lifecycle only; no real transfers, payment processing, ledger or balance mutation. Account creation/closure for synthetic records; immutable transaction history imported by developer-only fixture path.

## Data and ownership
account_db: accounts UUID PK, account_number synthetic unique, customer_id logical reference, currency CHAR(3), status OPEN/CLOSED, opened_at, updated_at, version. transaction_db: transactions UUID PK, account_id logical reference, external_ref unique, direction CREDIT/DEBIT, amount NUMERIC(19,2) >0, currency, occurred_at UTC, category; index (account_id, occurred_at, id). Amounts BigDecimal; aggregate by currency only.

## Interfaces and integration contract
/api/v1/accounts POST, GET /{id}, GET ?customerId, POST /{id}/close; /api/v1/transactions GET /{id}, GET ?accountId&from&to&page&size, GET /summary?accountId&from&to (per currency count, credit, debit, net); bounded half-open UTC ranges, stable sorting, errors per customer envelope. Customer/account existence validated via service ports + timeouts, no shared DB. No public transaction write endpoint. Define module-owned OpenAPI.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
