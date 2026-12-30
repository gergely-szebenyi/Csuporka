# Proposal

## Why

The user finds the app crowded and chose a simpler planner. The old decoration is already gone from the code, but the layout is still the old one.

## What Changes

- The content stands 24 from the edges, with the day at the page's edge (D8).
- The variety is a row of six icons with names; it is hidden while nothing is planned (D1, D2, D3).
- A clock icon beside the title replaces "↑ korábbi napok" (D4, D5, D6).
- "egy hétre előre lehet tervezni" and the honey color of a new household's empty days are gone (D7, D9).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-planner`: how the variety is shown, how past days are asked for, and no note below the last day.

## Shared Specs

The change depends on `specs/contract/domain-plan/spec.md` ("Plan entries change only within the planning window") and `specs/contract/api-conventions/spec.md` ("The backend's clock decides today"). It changes neither.

## Impact

- **Code**: `.planner`; the start spacing of the title, loading and failure components in `.designsystem`; a new clock icon.
- **Docs**: `mobile/AGENTS.md`.
- No change in `contract/`, `backend/` or the build files.
