# Target architecture (planned unless verified)
Employee portal → API Gateway → independent banking and AI services. Monorepo with independent deployables; Java 21/Spring Boot, Maven, PostgreSQL per service, separate credentials. No cross-service joins or foreign keys. REST initially; Kafka/outbox for asynchronous workflows later.

```mermaid
flowchart TD
 P[Presentation] --> A[Application ports and services]
 I[Infrastructure adapters] --> A
 A --> D[Domain]
 I --> D
```
Runtime: controller → input port → transaction decorator → use case → domain and output port → persistence adapter → PostgreSQL. Domain has no Spring/JPA dependencies. Explicit bean wiring; TransactionTemplate in infrastructure. No shared business-domain libraries.

## Planned services
ms-customer, ms-account, ms-transaction, ms-document, ms-knowledge, ms-ai-assistant, ms-banking-mcp, ms-audit, api-gateway; Next.js portal. Spring AI primary; OpenAI cloud, optional Ollama local; LangChain4j comparison only. Keycloak/RBAC before public exposure.

## Document ingestion (future)
ms-document validates upload → private MinIO bucket (original file) + PostgreSQL metadata/outbox → Kafka document.uploaded.v1 → ms-knowledge extracts with Tika/PDFBox, chunks, embeds, stores pgvector. Idempotent consumer, retries/DLQ, versioning, ACL filtering, orphan cleanup. MinIO local Compose API 9000/console 9001; service credentials, no public bucket. Redis optional cache. No AI direct SQL; tools invoke authorized services; audit and human approval for high-risk writes/credit recommendations.
