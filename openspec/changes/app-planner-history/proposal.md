# Proposal

## Why

The planner shows only the coming week. The user also wants to see what the household cooked before.

## What Changes

- "↑ korábbi napok" adds the seven days before the oldest shown one, as often as the user wants (D1, D2).
- The title and the variety block stay above the list and follow the days on the screen (D3, D4).
- Past days are faint and open their recipe; weeks are separated by name (D5, D6).
- Past days load, fail and reload without disturbing the coming week (D7, D8).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-planner`: past days, and a header that follows the days on the screen. The capability comes from `app-planner-week`, which is archived first.

## Shared Specs

The change implements the app's side of `specs/contract/domain-plan/spec.md` ("Plan entries change only within the planning window") and depends on `specs/contract/api-conventions/spec.md` ("Lists are returned whole", "The backend's clock decides today"). It changes neither.

## Impact

- **Code**: `.planner`.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/chunks/15-be-planner.md` (the range of D8), `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
