# Phase 06 — Event-driven document ingestion
Status: planned; implementation evidence belongs in PROGRESS.md. Entry prerequisite: 05.

## Scope and decisions
Add ms-document, MinIO object storage, Kafka ingestion and transactional outbox. Replace fixture-only path for user-uploaded synthetic SOPs, not direct shared DB access. Support revisions, asynchronous statuses, idempotent reprocessing and ACL propagation.

## Data and ownership
document_db: documents(id,title,created_by,ACL,status/version), document_versions(id,document_id local FK,version,bucket,key,checksum,content_type,size,status,created_at), outbox(event_id,aggregate_id,type,payload,status,attempt,next_attempt_at); knowledge inbox unique event_id and revision indexing. Private MinIO buckets, scoped credentials. Version activation only after complete indexing; stale events cannot resurrect old content.

## Interfaces and integration contract
POST /api/v1/documents multipart (202), GET list/status /{id}, POST /{id}/versions, authorized download; upload max default 20 MiB PDF/DOCX/TXT, reject unsafe types/path traversal. Kafka document.uploaded.v1 {eventId,documentId,versionId,version,objectKey,checksum,ACL reference,occurredAt,schemaVersion}; document.indexed.v1 / document.failed.v1; no raw file in events. Status UPLOADED/PROCESSING/INDEXED/FAILED with transition guards; retry/DLQ topic and approved local replay.

## Implementation and boundaries
Follow AGENTS.md, docs/CODING_CONVENTIONS.md and the actual preceding phase contracts. Keep bounded contexts, independently deployable services, separate DB ownership, versioned APIs and migration compatibility. Resolve conflicting local decisions before edits; use ADRs for any approved changes. Do not implement future phase functionality or use live bank data. Read only the current task and relevant sections.
