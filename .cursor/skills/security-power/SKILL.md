description: SecurityPower entry: plan → tool choice → script record → run in one Docker container → executing-agent report/PR. Use when the user asks for security scan or SecurityPower.
---

# SecurityPower

Security code workflow for agents. Composable steps so the agent runs scans correctly. Depends on [trailofbits/skills](https://github.com/trailofbits/skills) (static-analysis, insecure-defaults, testing-handbook-skills, etc.).

**Paths**: Scripts/plan → `.security-power/` (e.g. `scan-scripts.json`, `last-plan.json`). Reports → `.security-power/.output/`.

**Flow**: First — if repo is git-managed, add `.security-power/.output/` to `.gitignore`. Then: plan (steps, scripts in `scan-scripts.json`) → scan-tool-choice (if no scripts) → scan-script-record (persist scripts) → **scan-in-docker** and/or **threat-modeling** → executing-agent (report + optional PR).

| Skill | Role |
|-------|------|
| plan | Default 8 steps; read/write scan-scripts.json; ensure scripts set; call scan-in-docker |
| scan-tool-choice | Pick tool per step when step has no scripts |
| scan-script-record | Persist scripts; record even when step skipped |
| scan-in-docker | Copy code to one container; run selected steps inside it; copy reports to .output/ |
| threat-modeling | Threat model (scope = entire / single commit / range); report with scope; not in Docker |
| executing-agent | Report + fix suggestions; PR when code fix |

**Done**: All chosen steps pass and executing-agent produced report (and optional PR).

## Required rule

**All scan script execution MUST happen inside one Docker container** via the scan-in-docker flow. Do **not** run scan scripts (e.g. `npm audit`, `gitleaks`, `trivy`) directly on the host; that skips Docker and is non-compliant.

## User vs agent

- **User**: Only inputs chosen options (e.g. plan `1+2+3`, tool choice, threat scope `1` / `2+hash` / `3+start+end`).
- **Agent**: Reads user input and **writes** `last-plan.json` and `scan-scripts.json`. User does **not** edit these files.

---

## Execution flow

### 0. First (git projects)

If the project is under **git** (`.git` exists), add to **`.gitignore`** so reports are not committed:

- `.security-power/.output/`

Optionally `.security-power/` if you want to ignore plan/script files too.

### 1. Plan selection

- **Default steps** (step index → step_id): 1 compile, 2 secret-scan, 3 dependency-scan, 4 static-scan, 5 package-scan, 6 dynamic-scan, 7 fuzzing, 8 threat-modeling.
- Read **last plan** from `.security-power/last-plan.json` if it exists; else default = all 8 steps.
- **Show user** options (e.g. confirm last plan or full `1+2+3+4+5+6+7+8`, or subset like `1+2+3`).
- **Ask user** to reply with:
  - **Confirm**: "执行" / "执行计划" / "确认" / "run" → use current default.
  - **New plan**: step indices with `+` or `,`, e.g. `1+2+3` or `1+3+5+8`.
- **Agent**: Parse input → map to step_id list → **write** `.security-power/last-plan.json`.

### 2. Scripts per step (except threat-modeling)

- Read `.security-power/scan-scripts.json`.
- For each step in the selected plan **except threat-modeling**: if the step has no `tool`/`scripts`:
  - **scan-tool-choice**: Present candidate tools, **ask user to pick one**; agent writes `tool` to `scan-scripts.json`.
  - **scan-script-record**: Agent sets `scripts` for that tool, writes to file. Record scripts even when step is skipped.
- **threat-modeling**: No script setup; not run in Docker.

**Per-step tools reference**:

| step_id         | candidates |
|-----------------|------------|
| compile         | npm, yarn, pnpm, cargo, make, cmake, go |
| secret-scan     | gitleaks, trufflehog, detect-secrets |
| dependency-scan | npm/yarn/pip/cargo audit, trivy, OSV |
| static-scan     | semgrep, codeql, SARIF |
| package-scan    | trivy, syft, grype |
| dynamic-scan    | DAST (per project) |
| fuzzing         | libFuzzer, AFL, go-fuzz, Jazzer |

### 3. Run steps

- **threat-modeling** (if in plan): Run **outside** Docker. Scope = user input: `1` (entire), `2+<commit-hash>`, or `3+<start-hash>+<end-hash>`. Resolve branch/commits; write report to `.security-power/.output/` with **Scan info** (branch, SCOPE_START_COMMIT, SCOPE_END_COMMIT, SCOPE_END_BRANCH, commits) and **Threat modeling scope**. Do not run threat-modeling inside the scan container.
- **All other steps**: Run **only** via **scan-in-docker**:
  1. Start **one** container (e.g. `docker run -d --name security-power-scan ...`).
  2. Copy code + `.security-power/` (exclude `.security-power/.output/`) into container (e.g. `/workspace`).
  3. For each step in `last-plan.json`: verify/install tool from `scan-scripts.json`, then run step’s `scripts[]` in order inside container; write reports to container `.security-power/.output/`. On failure: record and continue; summarize at end.
  4. Copy `.security-power/.output/` from container to host.
  5. Stop/remove container.
- **Agent** may update `last-plan.json` with steps actually run and, after review, update `scan-scripts.json` if scripts were fixed during run.

### 4. Executing-agent (report and optional PR)

- **Input**: Step pass/fail, reports under `.security-power/.output/` (SARIF, JSON, text).
- **Output**:
  1. **Report** in `.security-power/.output/`: per step (especially failed/findings) — issue summary (what, severity, scope), fix suggestions (concrete), refs (file:line, rule ID, report snippet).
  2. **Optional PR**: When fixes are code/config, implement locally and open PR; title/description map to issues and fixes. If fixes are process/docs only, no PR. Before PR, ensure build/tests pass (e.g. compile step).

---

## Checklist

```
- [ ] .security-power/.output/ in .gitignore (if git)
- [ ] Plan selected; last-plan.json and scan-scripts.json written by agent
- [ ] All scan steps (except threat-modeling) run inside one Docker container
- [ ] Reports in .security-power/.output/
- [ ] Executing-agent report (+ optional PR) produced
```

## Output

Per-step pass/fail; reports under `.security-power/.output/`; executing-agent report and optional PR.

## Examples (user input)

- "做一次安全扫描" / "security scan" / "SecurityPower" → 进入流程；无 last-plan 时默认 1–8，可请用户确认或输入如 `1+2+3+4`。
- 确认执行："执行" / "执行计划" / "确认" / "run" → 使用当前默认计划。
- 新计划：`1+2+3`、`1+3+5+8`（步骤序号，`+` 或 `,`）。
- 威胁建模范围：`1` 整库，`2+<hash>` 单提交，`3+<start>+<end>` 提交区间。

## Additional resources

- Upstream repo and sub-skills: [reference.md](reference.md)
