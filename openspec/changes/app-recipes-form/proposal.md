# Proposal

## Why

The app shows and deletes recipes but cannot add or change one. The form completes the recipe collection before `app-recipes-connect` gives it real data.

## What Changes

- Add one form for new and existing recipes (Figma 4.5-4.7): name, description, ingredient lines, categories (D3, D4, D6).
- Add a unit picker sheet for the ingredient lines (D5).
- Add the buttons that lead to the form: "Új recept", "Első recept hozzáadása" and the pencil (D1).
- Hide the bottom bar and the rail while the form is open (D2).
- Ask before leaving a changed form (D7).
- Reload a recipe's details every time they are shown (D8).

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-recipe-form`: how the user adds and edits a recipe, what the form checks, and what happens when saving fails or the user leaves.

### Modified Capabilities

- `mobile/app-navigation`: a task screen covers the tabs.

## Shared Specs

This change adds or changes no `specs/contract/` requirement. It implements the app's part of:

- `specs/contract/domain-recipe`: "Recipe fields", "Ingredient lines", "Categories are a fixed set", "Recipe names need not be unique".
- `specs/contract/contract-validation`: "Both sides check requests with the contract's validators".

## Impact

- **Code**: `.recipes` (form screen, ViewModel, fields, unit sheet; two new repository functions), `AppTextField`, `AppNavigation`, new strings.
- **Docs**: `mobile/AGENTS.md`, the chunk `13-app-recipes-ui.md`, `docs/concepts.md`.
- No change in `contract/`, `backend/` or the build files.
