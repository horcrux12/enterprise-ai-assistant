# Phase 01.1 — Foundation reconciliation
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: existing repository inspection; no previous phase.

## Scope and decisions
Existing Java 21/Maven monorepo, ms-customer skeleton, Compose PostgreSQL 16, Flyway V1 and Actuator. Treat existing working repository as authoritative; restore missing foundation only, never reinitialize or overwrite local settings. No AI or new services.

## Data and ownership
Customer DB has its original V1 schema and flyway history; local app listens on configured port (starter 8081). Keep loopback bindings and environment secrets.

## Interfaces and integration contract
Existing starter root POM, module POM, application.yml, compose.yaml, README; no new API except /actuator/health.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
