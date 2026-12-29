# Proposal

## Why

The planner needs a way to choose a recipe for a day. The recipe screens already have the rows and the search for it.

## What Changes

- Add the sheet "Mit főzzünk?" (Figma 3.1) for choosing a recipe (D3-D6). Nothing opens it until `app-assign-ui` (D2).
- Show every sheet as a card in the middle of a wide window (D7).

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-recipe-picker`: how the user finds and chooses a recipe for a day.

### Modified Capabilities

- `mobile/app-components`: sheets are cards in a wide window.

## Shared Specs

This change adds, implements or depends on no `specs/contract/` requirement beyond those of `app-recipes-ui`.

## Impact

- **Code**: `.recipes` (the sheet; the list's rows become shared), `AppSheet`.
- **Docs**: `mobile/AGENTS.md`, `13-app-recipes-ui.md`, `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
