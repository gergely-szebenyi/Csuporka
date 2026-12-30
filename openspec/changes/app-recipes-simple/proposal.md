# Proposal

## Why

The user finds the app crowded and chose simpler recipe screens. The list shows letters, a count and a search field that are not needed at once, and the details repeat a link that is already in the text.

## What Changes

- A row shows the name with every category below it; the letters and the count are gone (D1).
- Search and "Új recept" are icons in the top bar, and the search field opens there (D2, D3).
- The details show categories, ingredients and description in this order, with links only in the text (D4, D5, D6, D7).
- The picker shows the same rows (D8).

Nothing is breaking.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `mobile/app-recipe-collection`: rows, search, the order on the details, and links.
- `mobile/app-recipe-picker`: the rows it shares with the collection.
- `mobile/app-recipe-form`: where a saved recipe appears, without the letter.
- `mobile/app-recipes`: a reference to Figma frames that no longer exist.

## Shared Specs

The change depends on `specs/contract/domain-recipe/spec.md` ("Categories are a fixed set", "Ingredient lines") and changes nothing in `specs/contract/`.

## Impact

- **Code**: the list, the details and the picker in `.recipes`; the top bar in `.designsystem`.
- **Docs**: `mobile/AGENTS.md`.
- No change in `contract/`, `backend/` or the build files.
