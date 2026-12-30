# Proposal

## Why

The planner is the app's home screen, and it is still a placeholder. The recipes it needs are there.

## What Changes

- Replace the Tervező placeholder with the plan of the seven days from today (Figma 2.1, D3).
- Show which categories the seven days cover (D9).
- Open a planned recipe from its day (D6).
- Load, refresh and fail as the recipe collection does (D15).

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-planner`: what the planner shows for each day, the variety of the week, and how the plan is loaded.

### Modified Capabilities

None. `mobile/app-navigation`, "Tabs without a feature show a placeholder", already covers a tab whose placeholder is replaced.

## Shared Specs

The change implements the app's side of `specs/contract/domain-plan/spec.md` ("Plan entries", "Today is decided in Budapest time") and `specs/contract/api-conventions/spec.md` ("The backend's clock decides today"). It changes neither.

## Impact

- **Code**: `.planner`, `.domain.plan`, new planner components, `.recipes` (its details open from another tab).
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/chunks/12-app-planner-ui.md`, `16-app-assign-ui.md`, `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
