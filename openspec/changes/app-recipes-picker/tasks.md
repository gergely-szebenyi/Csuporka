# Tasks

Run the Gradle commands from `mobile/`.

## 1. Sheet

- [x] 1.1 Give `AppSheet` its card form from 600dp (D7), with previews in light and dark. Verify with `AppSheetUiTest` on both platforms: a card in a wide window, a bottom sheet in a narrow one, and a tap outside closes both.

## 2. Picker

- [x] 2.1 Share the rows between the collection and the picker. Verify that the existing `RecipeListScreenUiTest` still passes unchanged.
- [x] 2.2 Add `RecipePickerSheet` with previews in light and dark. Verify it against Figma `26:248` and `61:3654`, and with `RecipePickerSheetUiTest` on both platforms: choosing, searching, nothing found, loading, failed with retry, no recipes.

## 3. Docs

- [x] 3.1 Update `mobile/AGENTS.md`, `docs/breakdown/chunks/13-app-recipes-ui.md` and `docs/concepts.md`. Verify that every name they mention exists.

## 4. Final checks

- [x] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-recipes-picker --strict` pass, and that the app launches on Android and iOS.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow.
- Plan `app-planner-ui` next.
