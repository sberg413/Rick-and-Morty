---
name: phased-implementation
description: >-
  Implement or resume a single phase of an existing multi-phase engineering
  plan. Use when the user requests phased implementation, execution of a
  specific phase, or continuation of the next unfinished phase. Reconcile
  repository state with documented progress, obtain explicit approval,
  verify incremental changes, and record results before stopping for review.
  Exclude requests limited to creating, reviewing, or revising a plan.
---

# Phased implementation

## 1. Establish context

Read applicable AGENTS.md instructions and the specified plan. Inspect the current branch, HEAD, relevant history, staged and unstaged diffs, and untracked files. Reconcile documented progress with repository evidence. Identify discrepancies and pre-existing changes. Resolve material ambiguities with the user before editing.

## 2. Select the phase

Select the requested phase or the first unfinished phase in plan order, including partial work. Check dependencies, prerequisites, and evidence for previously satisfied criteria. If no work remains, report that and stop. Flag unmet prerequisites without silently switching phases.

## 3. Define scope and obtain approval

Present the remaining objectives, affected areas, exclusions, risks, prerequisites, proposed change groups, and acceptance criteria. Derive verification commands from repository instructions and the plan. Identify available baselines and how to measure any missing ones.

Wait for explicit user approval of this scope before editing files or implementing changes. On resumption in a new session, repeat reconciliation and obtain approval for the remaining work.

## 4. Implement incrementally

Capture needed baseline measurements before changing the relevant behavior when feasible. Implement only the approved phase in small, logically related groups. Preserve unrelated and pre-existing work. Avoid incidental cleanup.

## 5. Verify and handle blockers

After each group, run relevant checks before proceeding. Compare equivalent measurements under comparable conditions. Report deltas, regressions, and missing or incomparable baselines. Distinguish observed pre-existing failures from new failures and uncertain causes.

Investigate failures and recheck fixes within scope. Never weaken tests, suppress errors, or relax acceptance criteria to make checks pass. If resolution requires work outside scope, stop implementation, record and report the blocker, and request a decision before expanding scope.

## 6. Record progress

Use the existing plan as the handoff across sessions. Follow its conventions and checkpoint meaningful progress, including partial or blocked work. Record actual changes, commands and outcomes, baseline comparisons, outstanding issues, remaining work, and the next actionable step. Separate verified results from assumptions and identify failed, blocked, or unexecuted checks with reasons.

Run phase-wide checks and assess each acceptance criterion against evidence. Mark complete only when every criterion is satisfied and verified.

## 7. Prepare for review and stop

Inspect the final diff and Git status for scope and unintended changes. Summarize phase status, changes, verification evidence, unresolved risks, and any decision needed. Stop for review without committing or starting another phase.
