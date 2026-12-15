# Persistent execution checkpoint (v3)
Template only. Preserve existing live v2 checkpoint and history. Update after each task/gate or before stop. Root PROGRESS.md summarizes phase status; per-phase registered progress ledger contains task evidence (legacy Part 2 at root).
- Mode / explicit authorized scope: Not started
- Current phase / batch / task / gate: None
- Last verified phase and task: None recorded
- Next phase / task: 01.1 / P01-01-01 (subject to repository reconciliation)
- UTC checkpoint time and Git HEAD/diff fingerprint: Not recorded
- Pre-existing developer changes / partial changed paths: Not inspected
- Latest command, exit, test counts, report paths: None
- Outstanding mandatory checks / optional external checks: None recorded
- Failed attempts and blocker: None recorded
- Required intervention and next safe action: None recorded
- Resume: use docs/prompts/RESUME_EXECUTION.md; reconcile actual files and test evidence against registered ledger and checklist.
No secrets, real PII or sensitive raw logs. Never mark verified independently of evidence. If interrupted between updates, reconcile conservatively. No automatic scope expansion.
