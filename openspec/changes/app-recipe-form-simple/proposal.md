# Proposal

## Why

The user finds the app crowded and chose a simpler recipe form. Today the form shows everything at once, and a recipe is deleted on its details, where a reader does not need it.

## What Changes

- "Mentés" is a check icon, and an existing recipe has a trash icon beside it (D1).
- The ingredients come right after the name; the captions and "(nem kötelező)" are gone (D2).
- The description and the categories are folded rows, one tap away (D3, D4, D5).
- Deleting moves from the details to the form, with its dialog, its failure message and its way back (D6, D7, D8).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-recipe-form`: the folded description, the category sheet, the order of the problems, and deleting.
- `mobile/app-recipe-collection`: the details no longer delete.
- `mobile/app-navigation`: what a wide window shows after a delete.

## Shared Specs

The change depends on `specs/contract/domain-recipe/spec.md` ("Ingredient lines", "Categories are a fixed set") and changes nothing in `specs/contract/`.

## Impact

- **Code**: the form, the details and the navigation in `.recipes`; closing a pane from outside in `.panes`; a check icon and disabled icon buttons in `.designsystem`.
- **Docs**: `mobile/AGENTS.md`.
- No change in `contract/`, `backend/` or the build files.
