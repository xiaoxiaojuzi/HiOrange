# SecurityPower reference

## Source

- **Repo**: [xiaoxiaojuzi/SecurityPower](https://github.com/xiaoxiaojuzi/SecurityPower)
- **Dependencies**: [trailofbits/skills](https://github.com/trailofbits/skills)

## Sub-skill paths in upstream

- `plan/SKILL.md` — Plan steps and scan-scripts.json
- `scan-tool-choice/SKILL.md` — Choose tool when step has no scripts
- `scan-script-record/SKILL.md` — Persist scripts (including skipped steps)
- `scan-in-docker/SKILL.md` — Run all scans in one Docker container
- `threat-modeling/SKILL.md` — Threat model with configurable scope
- `executing-agent/SKILL.md` — Report and optional PR

## Default scan steps

1. compile  
2. secret-scan  
3. dependency-scan  
4. static-scan  
5. package-scan  
6. dynamic-scan  
7. fuzzing
8. threat-modeling

When a step has no scripts in `scan-scripts.json`, use scan-tool-choice to pick a tool, then scan-script-record to persist the scripts.
