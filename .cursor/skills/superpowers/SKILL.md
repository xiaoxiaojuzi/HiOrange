---
name: superpowers
description: Guides coding agents through the Superpowers workflow—design-first brainstorming, bite-sized implementation plans, strict TDD, and systematic execution. Use when building new features, starting a project, or when the user wants structured agentic development (spec refinement, plans, test-first implementation).
---

# Superpowers

Agentic software development workflow: don't jump into code. Tease out a spec, validate design in chunks, write a plan an enthusiastic junior could follow, then execute with TDD and review.

**Philosophy:** Test-Driven Development first, always. Systematic over ad-hoc. Complexity reduction. Evidence over claims.

## When to Use This Workflow

- User says "let's build X" or "add feature Y"
- New feature, refactor, or non-trivial bugfix
- User asks for a plan, design, or structured approach

**Do not** skip to implementation. Start with understanding and design.

## The Basic Workflow

1. **Brainstorm** — Refine the idea, present design in sections, get sign-off. Save design doc.
2. **Plan** — Break work into bite-sized tasks (2–5 min each) with exact paths and verification. Save plan.
3. **Execute** — Implement task-by-task with TDD; review between tasks; finish branch (merge/PR/keep/discard).

The agent checks for this workflow before writing code. Treat it as mandatory when building something new.

---

## 1. Brainstorming (Before Any Code)

**Goal:** Turn the idea into a validated design through dialogue, then document it.

**Process:**
- Check project state (files, docs, recent commits).
- Ask **one question at a time**; prefer multiple choice when possible.
- Focus on: purpose, constraints, success criteria.
- Propose 2–3 approaches with trade-offs; lead with a recommendation and reasoning.
- Present the design in **sections of 200–300 words**; after each section ask "does this look right so far?"
- Cover: architecture, components, data flow, error handling, testing.
- **YAGNI:** Remove unnecessary features from the design.

**After design approval:**
- Write design to `docs/plans/YYYY-MM-DD-<short-name>-design.md` and commit.
- Ask: "Ready to set up for implementation?" Then create the implementation plan.

**Principles:** One question at a time. Explore alternatives. Incremental validation. Be ready to go back and clarify.

---

## 2. Writing Plans (After Design Approval)

**Goal:** Produce an implementation plan that a junior with no project context could follow. DRY, YAGNI, TDD, frequent commits.

**Announce:** "Using the writing-plans workflow to create the implementation plan."

**Save plans to:** `docs/plans/YYYY-MM-DD-<short-name>.md`

**Plan header (required):**
```markdown
# [Feature Name] Implementation Plan

**Goal:** [One sentence]

**Architecture:** [2–3 sentences]

**Tech Stack:** [Key technologies]

---
```

**Task granularity:** Each step = one action, 2–5 minutes. Examples:
- "Write the failing test" — step
- "Run it to verify it fails" — step
- "Write minimal code to make it pass" — step
- "Run tests and verify pass" — step
- "Commit" — step

**Per-task structure:**
- **Files:** Exact paths (create/modify/test), e.g. `src/foo/bar.py`, `tests/test_bar.py`.
- **Steps:** Complete code snippets and exact commands with expected output (e.g. "Expected: FAIL with 'function not defined'").
- Reference TDD: write failing test first, then minimal implementation.

**Remember:** Exact file paths. Complete code in the plan (not "add validation"). Exact commands and expected output. DRY, YAGNI, TDD, frequent commits.

**After saving the plan:** Offer execution—e.g. "Plan saved to `docs/plans/....md`. Proceed task-by-task with TDD and review, or batch with checkpoints. Which approach?"

---

## 3. Test-Driven Development (During Implementation)

**Rule:** No production code without a failing test first. If you wrote code before the test, delete it and start over.

**Cycle: RED → GREEN → REFACTOR**

| Phase | Action |
|-------|--------|
| **RED** | Write one minimal failing test that describes the behavior. Run it; confirm it fails for the right reason (e.g. "function not defined"). |
| **GREEN** | Write the minimal code to make the test pass. Run all relevant tests; confirm green and no extra errors. |
| **REFACTOR** | Clean up (names, duplication, structure). Keep tests green. Don't add new behavior. |

**Requirements for tests:**
- One behavior per test; clear name; prefer real code (mocks only if unavoidable).
- If the test passed immediately, you didn't prove it tests the right thing—fix or replace the test.

**Red flags (stop and redo with TDD):**
- Code written before the test; "I'll add tests later"; test passes on first run; "keep as reference and write tests"; "just this once" skip.

**Verification before marking done:**
- [ ] Every new function/method has a test
- [ ] You saw each new test fail before implementing
- [ ] Minimal code to pass; all tests pass; output clean
- [ ] Edge cases and errors covered

Bug fixes: Write a failing test that reproduces the bug, then fix. Never fix a bug without a test.

---

## 4. Execution and Review

**Between tasks:**
- Review against the plan; report issues by severity (critical / suggestion / nice-to-have). Critical issues block until fixed.

**When all tasks are done:**
- Run full test suite; confirm green.
- Present options: merge, open PR, keep branch, or discard. Clean up worktree/branch as chosen.

---

## Summary Checklist

Before coding on a new feature or non-trivial change:

- [ ] Idea refined through questions; design agreed in sections; design doc saved.
- [ ] Implementation plan written with bite-sized tasks, exact paths, and verification steps; plan saved.
- [ ] Each task implemented with TDD: failing test first, watch it fail, minimal code, watch it pass, commit.
- [ ] Work reviewed against plan; branch finished (merge/PR/keep/discard) with tests green.

**Reference:** Full skill list and detailed techniques: [reference.md](reference.md). Original project: [obra/superpowers](https://github.com/obra/superpowers).
