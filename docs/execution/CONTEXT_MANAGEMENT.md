# Context and token efficiency
Load AGENTS.md, current progress/handoff and execution plan once; use the registry/index and only the active phase specification for scope. For each task load only its references and relevant source/test files. Use targeted rg, git diff --stat, file paths and bounded log excerpts; avoid target/, binaries, dependency caches, unrelated services and broad grep output. Do not log secrets or dump environment variables.

Prefer incremental compilation and targeted tests. Run full required suites at quality gates; reuse valid evidence from unchanged code/config/environment. Read failing reports, not every successful build log. Quiet Maven output may hide counts: read relevant Surefire/Failsafe summaries. Never reduce safety or mandatory verification to save tokens.

Keep status updates short. Persist concise checkpoints instead of repeating architecture and full source code. Reasoning recommendations are advisory; developer chooses effort. Low for small mechanical tasks, Medium for standard features, High for concurrency/review. Long autonomous sessions may consume more tokens; batch mode/new sessions can bound context but savings are not guaranteed.

When context/time is constrained, finish a safe checkpoint if possible, persist exact in-progress state and return a resume prompt. No automatic compaction/restart is assumed. On resumed session read handoff/current progress and scoped diffs instead of reloading all prior task specs.
