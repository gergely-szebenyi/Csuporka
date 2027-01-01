# Proposal

## Why

The reports show code whose tests run but would not notice a mistake, for example the guard against deleting an account twice. Wave 4 connects these parts to the backend, so the tests should be reliable before it.

## What Changes

- Leave code that no host test can run out of the reports, by rules instead of names where possible (D5, D9).
- Move preview samples to `*Previews.kt` files (D5).
- Add the missing host tests in `auth`, `network`, `notifications`, `profile`, `recipes`, `shopping`, `planner` and `domain`, and in `contract/` (D1, D4).
- Simplify redundant code that a mutant shows, with the same behavior (D7).
- Let every test double wait before it answers (D6).
- Report the effect of the cleaned reports and of the new tests separately (D3).

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. Behavior does not change; `.openspec.yaml` sets `skip_specs`.

## Shared Specs

None added or implemented. The new tests depend on these being unchanged:

- `contract/api-errors`: "Field error codes"

## Impact

Tests in `contract/` and `mobile/`, the plugin in `mutation-testing/`, and the coverage filter in `mobile/shared/build.gradle.kts`. Product code changes only by moved preview samples and simplified redundant code. New dependency of the plugin: `kotlin-metadata-jvm`. Needs the change `mutation-testing`, which is not committed yet.
