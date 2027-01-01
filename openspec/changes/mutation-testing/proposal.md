# Proposal

## Why

Coverage shows which lines the tests run, not whether the tests would notice a mistake in them. Wave 4 adds more logic, so weak tests should be visible before it.

## What Changes

- Add `./gradlew mutationReport` in `contract/` and `mobile/` (D1, D2, D3, D5).
- Leave out UI and compiler-made code (D4).
- Keep PIT out of every other build (D6).
- Describe the command in both `AGENTS.md` files.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. This is developer tooling; `.openspec.yaml` sets `skip_specs`.

## Shared Specs

None added, implemented or depended on.

## Impact

A new build, `mutation-testing/`, the shared version catalog, and the build files of `contract/` and `mobile/`. No product code, no CI change.
