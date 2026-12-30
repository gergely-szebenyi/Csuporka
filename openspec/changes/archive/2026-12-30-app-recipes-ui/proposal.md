# Proposal

## Why

The app has a design system and navigation, but no feature: every tab is a placeholder. The recipe collection is the first real feature the user can tap through, and `app-assign-ui` and `app-recipes-connect` build on it.

## What Changes

This is the first of three changes for the chunk (D1).

- Add the recipe collection (Figma 4.1, 4.2): the household's recipes under their letters, with search and pull to refresh (D5-D8).
- Add a recipe's details (Figma 4.3, 4.4): categories, description, ingredients, and links that open in the browser (D10).
- Delete a recipe after a confirmation (Figma 4.8, D11).
- Add the loading, empty and failed states of both screens (D9).
- Add a "Receptek" row to the Profil placeholder that opens the collection (D3).
- Show 14 sample recipes held in memory until `app-recipes-connect` (D2).
- Add `AppPage` to the design system: the frame every feature screen uses, at most 600 wide (D12, D13).

The buttons that lead to the recipe form come with the form (D4). Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-recipe-collection`: how the user reaches, browses and searches the household's recipes, reads a recipe, opens its links and deletes it.

### Modified Capabilities

- `mobile/app-navigation`: "Tabs without a feature show a placeholder": the Profil placeholder also has the row that opens the recipes.

## Shared Specs

This change adds or changes no `specs/contract/` requirement. It implements the app's part of:

- `specs/contract/domain-recipe`: "Links live in the description", "The recipe collection is ordered by name" (the app keeps the order it gets), "Ingredient lines" (their order and labels).

It depends on:

- `specs/contract/domain-recipe`: "Recipe fields", "Recipe names need not be unique", "Categories are a fixed set", "Deleting a recipe removes its uses".
- `specs/contract/domain-household`: "Household data belongs to the household", "All members have equal rights", "Concurrent changes resolve as last write wins".

## Impact

- **Code**: the new package `com.prekogdevs.csuporka.mobile.recipes`; `AppPage` in `.designsystem.component`; category icons in `.domain.recipe`; the Profil graph and placeholder in `.profile`; `AppNavigation.kt` and `Koin.kt` in `.app`; new strings.
- **Build**: `koin-compose-viewmodel` in `gradle/libs.versions.toml` and `mobile/shared/build.gradle.kts`.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/OVERVIEW.md`, the chunks `10-app-household-ui.md`, `13-app-recipes-ui.md` and `20-app-recipes-connect.md`, `docs/concepts.md`.
- No change in `contract/` or `backend/`.
