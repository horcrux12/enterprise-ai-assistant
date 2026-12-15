# Generic execution plan — v3
Read AGENTS.md, docs/PROGRESS.md (root phase summary; existing Part 2 ledger), execution/HANDOFF.md, execution/PHASE_INDEX.md and relevant mode/quality/failure rules. PHASE_REGISTRY.json is the exact ordered registry (load a selected phase's entry via JSON parser, not all specs). Individual phase specification, execution plan, quality gates, checklist and registered progress ledger govern its tasks. Do not read all phase docs or all task files at once.

## Initialization
1. Resolve mode and target; validate it exists in registry. Project Mode authorizes the whole registered sequence. No unregistered phase, no Part 3. Review is read-only.
2. Inspect Git status and relevant files, preserving local edits. Merge v2/v3 progress per START_HERE.md; reconcile actual work/test evidence. Part 01.1 is a reconciliation/repair lane, not an instruction to rebuild. Prior verified tasks may be skipped only with applicable evidence; missing evidence requires targeted verification.
3. Check prerequisite phase exit gate and previous task; for an explicit narrow scope never backfill outside scope without approval. Project Mode starts earliest unverified required prerequisite. If a previously recorded Part 3 blocker exists, keep history, mark it superseded (not verified), and reopen only the actual next registered target.
4. Save authorized mode/target, next phase/task and pre-existing dirty paths in HANDOFF.md. Check necessary tools/credentials as each task needs them. Never provision paid/cloud resources or expose services without explicit approval.

## Task / phase loop
1. Read current phase spec/plan/gates and phase progress as needed; select next eligible task from registry. Read current task and referenced relevant source files only.
2. Mark task In progress in registered ledger, save handoff, implement minimum coherent change with tests. Respect phase boundary, architecture and user changes.
3. Run task checks and due batch gate; record evidence, inspect diff, verify test counts. Only Part 01.2 has named deferrals; discharge at specified tasks. If mandatory checks are unavailable/fail, mark Blocked; never silently skip. Optional cloud smoke is tracked separately, not mandatory.
4. Mark verified task/gate only after evidence, tick respective checklist and update handoff. Progress ledger holds evidence; checklist is a view of verified outcomes. If inconsistent, prefer conservative unverified status.
5. If next task is inside authorized scope, continue automatically; otherwise stop. At phase final gate require all tasks and checklist items verified, record phase status in root summary. In Project Mode advance to next registered phase only after this gate passes; do not skip blocked phases. In Phase/Batch/Task Mode stop at boundary.
6. Keep checkpoints at every task boundary, before stop and after phase gate. Reuse evidence when inputs unchanged; on regression reopen affected gate/tasks/dependents. Stop after max three distinct failed repairs, unresolved permissions, user cancellation, context/time limit or blocker; see FAILURE_RECOVERY.md.

## Final report
Summarize phases/tasks verified, gate results, test counts and report paths, optional external integration status, blockers and next action. English code/docs; Indonesian explanation. Project complete only after Phase 12 gate and all mandatory previous gates are verified/current. No promises of indefinite autonomous execution, automatic restarts or automatic model switches.
