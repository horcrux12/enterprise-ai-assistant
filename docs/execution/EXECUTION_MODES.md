# Execution modes
| Mode | Scope | Stop boundary |
|---|---|---|
| Task | Explicit task ID (default) | After task and due gate checkpoint |
| Batch | Explicit phase ID + batch ID (e.g. 02/B01) | End of named batch and gate |
| Phase | Explicit phase ID from PHASE_INDEX.md | Final phase gate |
| Project | All roadmap units 01.1, 01.2, 02–12 in order | Final Phase 12 gate |
| Resume | Saved authorized mode/target or explicit narrower target | Original boundary |
| Review | Named task/batch/phase/project (read-only) | Findings and evidence gaps |

Legacy aliases: Phase 01 Part 1 = 01.1; Phase 01 Part 2 = 01.2; bare B01–B05 without phase qualifies only if active/explicit phase is unambiguous; otherwise ask. Phase 01 with no part means both 01.1 and 01.2 only if explicitly requested as a range; otherwise request specificity. There is no Part 3. Unknown IDs stop with supported targets. Never invent scope.

Project Mode explicitly authorizes advancing across phases after gates, not destructive operations, real cloud calls, external publishing, commits/pushes or costs. Other modes never expand into another phase. All modes respect environment, approval, failure and context limits. No confirmation between successful tasks within authorized scope. Reasoning effort developer-selected; no automatic switch. Read relevant phase docs only.
