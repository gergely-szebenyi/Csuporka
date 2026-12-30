# Proposal

## Why

On a tablet every screen is a phone screen in the middle of an empty page. Figma shows two screens side by side.

## What Changes

- A wide window shows the planner with the shopping list or an open recipe, the collection with an open recipe, and the profile with the open notification settings (D1-D5).
- What is open stays open when the window is resized or rotated (D6).
- The shopping list has two columns in a wide window (D9).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-navigation`: two panes in a wide window.
- `mobile/app-shopping-list`: two columns. The capability comes from `app-shopping-ui`, which is archived first.

## Shared Specs

None.

## Impact

- **Code**: `.app`, `.designsystem.component`, `.planner`, `.recipes`, `.profile`, `.shopping`.
- **Docs**: `mobile/AGENTS.md`, `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
