# Phase 12 — Deployment and portfolio
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 11.

## Scope and decisions
Provide Docker images, Kubernetes manifests/Helm, CI/CD and portfolio documentation. Default local deployment (kind/minikube or equivalent). No public deployment, cloud account, billable SageMaker activity, registry push or remote CI changes without explicit approval. SageMaker exploration: optional documented adapter integration exercise with local stub; not a mandatory cloud dependency.

## Data and ownership
Per-service Kubernetes Deployment/Service, scoped Config/Secrets (values supplied externally), probes, resource requests/limits, network policy where supported, persistent infrastructure strategy with dev-only values; migration lifecycle and rollback compatibility.

## Interfaces and integration contract
Helm charts/values for local environment; CI workflows lint/build/unit/IT/frontend/security/image packaging; use local cluster smoke; release docs include startup, diagrams, demo, limitations, licenses and cost boundaries.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
