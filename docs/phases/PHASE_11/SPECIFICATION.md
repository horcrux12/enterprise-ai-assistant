# Phase 11 — Production readiness
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 10.

## Scope and decisions
Harden existing implementation; implement ms-audit, observability, resilience and evaluation. No production deployment, no real banking data. Use local load tests and reproducible reports rather than claims of compliance.

## Data and ownership
audit_db: append-only audit_events(event_id unique, actor_sub, action, resource_type, resource_id, outcome, correlation_id, occurred_at, safe_metadata); no raw prompt, token, file contents or real PII. Events via authenticated internal API/outbox/Kafka as appropriate; durable retry, access limited to authorized compliance role. OpenTelemetry tracing + Prometheus/Grafana + Jaeger local profiles.

## Interfaces and integration contract
Internal audit event ingestion, authorized GET /api/v1/audit/events with bounded filters pagination; correlation across gateway/services/AI/tool/approval. Actuator metrics internal. Redis cache only for explicitly scoped non-sensitive or authorization-aware read models with TTL/invalidation. Document SLO targets and hardware/fixture conditions.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
