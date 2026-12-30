# Proposal

## Why

The user finds the app crowded. The planner, the recipes and the shopping list are already simplified; the profile and the notifications still leave an empty column of 78 on the left and show a number that nobody needs there.

## What Changes

- The profile no longer shows the number of recipes (D1, D3).
- The profile, the household screens and the notification screens stand 24 from both edges (D2, D4).
- The old spacing and the parameters that chose between the two are removed, with the last code and descriptions of the old screens.

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-household`: the row "Receptek" has no number.

## Shared Specs

The change touches nothing in `specs/contract/`.

## Impact

- **Code**: `.profile`, `.notifications`, the shared rows, titles and states in `.designsystem`, and their callers.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/`.
- No change in `contract/`, `backend/` or the build files.
