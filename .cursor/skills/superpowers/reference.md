# Superpowers — Reference

Extended skill list and techniques from [obra/superpowers](https://github.com/obra/superpowers). Use when you need more detail than in SKILL.md.

## Skills Library (Original Superpowers)

**Testing**
- **test-driven-development** — RED-GREEN-REFACTOR; no production code without a failing test first; delete code written before tests.

**Debugging**
- **systematic-debugging** — 4-phase root cause process (hypothesize, test, fix, verify); root-cause-tracing, defense-in-depth, condition-based-waiting.
- **verification-before-completion** — Confirm the fix actually works before marking done.

**Collaboration**
- **brainstorming** — Socratic design refinement; one question at a time; present design in sections.
- **writing-plans** — Bite-sized tasks (2–5 min), exact paths, complete code, verification steps.
- **executing-plans** — Batch execution with human checkpoints.
- **dispatching-parallel-agents** — Concurrent subagent workflows.
- **requesting-code-review** — Pre-review checklist; report by severity; critical blocks progress.
- **receiving-code-review** — Responding to feedback systematically.
- **using-git-worktrees** — Isolated workspace on new branch; clean test baseline.
- **finishing-a-development-branch** — Verify tests; merge/PR/keep/discard; clean up worktree.
- **subagent-driven-development** — Fresh subagent per task; two-stage review (spec compliance, then code quality).

**Meta**
- **writing-skills** — Create new skills; best practices and testing methodology.
- **using-superpowers** — When to invoke skills; invoke before any response if a skill might apply.

## Philosophy (Summary)

- **Test-Driven Development** — Write tests first, always.
- **Systematic over ad-hoc** — Process over guessing.
- **Complexity reduction** — Simplicity as primary goal.
- **Evidence over claims** — Verify before declaring success.

## TDD Rationalizations to Reject

| Excuse | Reality |
|--------|--------|
| "Too simple to test" | Simple code breaks; test takes little time. |
| "I'll test after" | Tests that pass immediately prove nothing. |
| "Already manually tested" | Ad-hoc ≠ systematic; no record, can't re-run. |
| "Deleting X hours is wasteful" | Sunk cost; unverified code is technical debt. |
| "Keep as reference, write tests first" | That becomes testing-after; delete means delete. |
| "TDD will slow me down" | TDD finds bugs before commit; faster than debugging after. |

## Plan Task Template (Detailed)

Each task in the plan should include:

- **Files:** Create: `exact/path/file.ext`; Modify: `path/file.ext:start-end`; Test: `tests/path/test_file.ext`
- **Step 1:** Write the failing test (full snippet).
- **Step 2:** Run command; expected: FAIL with specific message.
- **Step 3:** Minimal implementation (full snippet).
- **Step 4:** Run command; expected: PASS.
- **Step 5:** Commit (exact `git add` and `git commit -m "..."`).

Reference relevant skills (e.g. TDD, systematic-debugging) in the plan where they apply.
