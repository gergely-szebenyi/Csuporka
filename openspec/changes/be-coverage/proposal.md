# Proposal

## Why

Nothing shows which parts of the backend have no test. Wave 4 adds more logic, so the gaps should be visible before it.

## What Changes

- Add `./gradlew coverageReport` in `backend/`: an HTML report and the total line coverage (D1, D2, D5).
- Add `./gradlew coverageDiff`: the untested lines among the changed ones (D6, D7).
- Leave out code without logic of its own (D3).
- Keep Kover out of every other build (D4).
- Describe the commands in `backend/AGENTS.md`.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. This is developer tooling; `.openspec.yaml` sets `skip_specs`.

## Shared Specs

None added, implemented or depended on.

## Impact

`gradle/libs.versions.toml` and the build files of `backend/`. No product code, no CI change. `coverageDiff` needs `uv` on the developer's machine.
