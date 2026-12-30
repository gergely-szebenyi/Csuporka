# Proposal

## Why

The user finds the app crowded and chose a simpler shopping list. Today the same ingredient stands under every recipe that needs it, bought items stay between the missing ones, and the days repeat what the planner shows.

## What Changes

- One list in alphabetical order, with the same ingredients in one row (D1, D2, D3, D4).
- Bought items under the folded "Kipipálva" (D5, D6).
- "Receptek szerint" with one folded row per recipe (D7).
- No dates, and new columns in a wide window (D8).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-shopping-list`: how the items are merged, ordered, checked and folded.

## Shared Specs

The change depends on `specs/contract/domain-shopping-list/spec.md` ("Shopping list items", "Checked state is shared") and changes nothing in `specs/contract/`.

## Impact

- **Code**: `.shopping`; the folded row and the item row in `.designsystem`.
- **Docs**: `mobile/AGENTS.md`.
- No change in `contract/`, `backend/` or the build files.
