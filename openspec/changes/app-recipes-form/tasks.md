# Tasks

Run the Gradle commands from `mobile/`.

## 1. Content and rules

- [x] 1.1 Add `RecipeFormFields` with `RecipeFormFieldsTest` (design, "Fields"). Verify that the tests cover trimming, empty and incomplete lines, every limit, the order of the lines, and "changed back by hand".
- [x] 1.2 Add `createRecipe` and `updateRecipe` to the repository, with tests in `InMemoryRecipeRepositoryTest`. Verify that "Almás pite" lands before "Bableves" and "Csirkepaprikás" after "Cukkinis tészta".
- [x] 1.3 Add `RecipeFormViewModel` with `RecipeFormViewModelTest`. Verify that the tests cover a new and a loaded recipe, a failed load, a refused save, one save for two taps, both save failures, and the discard question.

## 2. Screen

- [x] 2.1 Extend `AppTextField` (D13) and add the ingredient row, the tiles and the unit sheet with previews in light and dark. Verify them against Figma 4.5, 4.7 and `57:7521`.
- [x] 2.2 Add `RecipeFormScreen` with its strings and previews, and `RecipeFormScreenUiTest`. Verify that the test passes on both platforms and covers typing, the errors, adding and removing lines, the unit sheet, the categories, the note and the dialog.

## 3. Navigation

- [x] 3.1 Add the route, the three ways in, the covered tabs and the details' reload. Verify that `RecipesNavigationUiTest` adds and edits a recipe on both platforms, that the bar and the rail are hidden meanwhile, and that `RecipeDetailViewModelTest` covers the reload.

## 4. Docs

- [x] 4.1 Update `mobile/AGENTS.md`, `docs/breakdown/chunks/13-app-recipes-ui.md` and `docs/concepts.md`. Verify that every name they mention exists.

## 5. Final checks

- [x] 5.1 Run the app on the Android emulator and the iOS simulator: the form in light, dark and at the largest text size, the keyboard over the lower fields, rotation on Android.
- [x] 5.2 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-recipes-form --strict` pass.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow.
- Plan `app-recipes-picker` next.
