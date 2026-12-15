# Enterprise AI Assistant — Development Kit v3
All 12 phases are specified: Phase 01 has Part 1 (foundation reconciliation) and Part 2 (existing customer reference), plus phases 02–12. No Phase 01 Part 3. This is documentation and execution instructions, not completed app code.

## Upgrade safely from v2
Extract into a separate staging directory first. Merge AGENTS.md, existing docs and new phase folders into repository; review Git diff. Preserve actual root PROGRESS.md (especially original Part 2 rows, deferred checks and logs), execution/HANDOFF.md, any existing phase progress/checklists, and README/code/config/applied migrations. Add v3 phase summary to root progress without replacing existing evidence; retain existing progress statuses after reconciliation. If old blocker says Part 3, preserve historical note as superseded, not verified. Do not reinitialize or reset DB. Reconcile architecture.md vs ARCHITECTURE.md on case-insensitive filesystems; use one canonical path and fix local links.
Original v2 Part 2 tasks remain docs/tasks/P01-02-*.md, its requirements at docs/PHASE_01_PART_2.md and evidence in root docs/PROGRESS.md; new phase-specific plan/gates/checklist link to those files. All other units have their own progress/checklist under docs/phases/. Registry maps canonical IDs to actual paths; do not copy old task files into alternate locations.

## Start Codex at repository root
- Full project: `Follow AGENTS.md. Execute docs/prompts/EXECUTE_PROJECT.md. Target: all phases 01.1–12. Resume from earliest unverified phase.`
- Phase: `Follow AGENTS.md. Execute docs/prompts/EXECUTE_PHASE.md. Target: 02.`
- Batch: `Follow AGENTS.md. Execute docs/prompts/EXECUTE_BATCH.md. Target: 02/B01.`
- Task: `Follow AGENTS.md. Execute docs/prompts/EXECUTE_TASK.md. Target: P02-01.`
- Resume: `Follow AGENTS.md. Execute docs/prompts/RESUME_EXECUTION.md. Resume saved scope.`
- Review: `Follow AGENTS.md. Execute docs/prompts/REVIEW_IMPLEMENTATION.md. Target: 02.`

Check docs/execution/PHASE_INDEX.md for phase and checklist locations. Agent reconciles existing evidence and skips only verified/current tasks. Task/batch/phase/project modes are bounded, checkpointed and stop at mandatory blocker. Project Mode crosses phases only after gates and never assumes indefinite run or automatic restart. Choose reasoning effort in Codex. Use local fake/scripted AI profiles and synthetic tests; true OpenAI/Ollama model, cloud SageMaker and remote CI/deploy optional and explicitly authorized when needed. Local infrastructure remains mandatory when specified. No charges or secret exposure. Full project execution may consume substantial quota; Batch Mode recommended for learning.
