# Proposal

## Why

The `AGENTS.md` files have rules, such as a `domain` package without Spring, that nothing checks. Wave 4 adds more code, so breaking one should show before a commit.

## What Changes

- Add the build `static-analysis/` with `./gradlew staticAnalysis`, `detekt` and `test` (D1, D2, D3).
- Accept today's detekt findings in a baseline file (D4).
- Describe the commands in `CLAUDE.md` and `.claude/tdd/project.md`.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. This is developer tooling; `.openspec.yaml` sets `skip_specs`.

## Shared Specs

None added, implemented or depended on.

## Impact

A new build and the shared version catalog. No product code, no change to the other builds or CI (D5).
