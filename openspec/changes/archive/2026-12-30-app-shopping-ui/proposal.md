# Proposal

## Why

The Bevásárlás tab is still a placeholder. The planned recipes it needs are there.

## What Changes

- Replace the placeholder with the shopping list of the coming seven days (Figma 5.1-5.3).
- Check items off, with the mark shown at once (D5).
- Add manual items and remove the checked ones (D7, D8).

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-shopping-list`: what the shopping list shows, how items are checked, and how manual items are added and removed.

### Modified Capabilities

None.

## Shared Specs

The change implements the app's side of `specs/contract/domain-shopping-list/spec.md` and changes nothing in it.

## Impact

- **Code**: `.shopping`, `.domain.shopping`, `AppGroupHeader`, `AppLinkEntry`, `AppToastHost`, the date texts of `.planner`.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/chunks/14-app-shopping-ui.md`, `19-be-shopping.md`, `24-app-shopping-connect.md`, `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
