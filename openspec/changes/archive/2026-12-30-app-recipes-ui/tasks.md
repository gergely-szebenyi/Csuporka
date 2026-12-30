# Tasks

Run the Gradle commands from `mobile/`.

## 1. Foundations

- [x] 1.1 Add `koin-compose-viewmodel` to the shared catalog (version from the Koin BOM) and to `commonMain` of `:shared` (D13). Verify that `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes. If a dependency version conflicts, stop and ask.
- [x] 1.2 Add `AppPage` with previews in light and dark, and `AppPageUiTest` (design, "Page frame"). Verify that the test passes on the iOS simulator and the Android emulator, and checks a 393dp window and the 600dp limit in an 820dp window.
- [x] 1.3 Add `RecipeRepository`, `InMemoryRecipeRepository`, `SampleRecipes` with the 14 recipes of Figma 4.1, and `recipesModule` with the repository in `appModules` (design, "Repository"). Verify that `InMemoryRecipeRepositoryTest` covers reading, deleting and a missing recipe, and that `KoinModulesTest` resolves the repository.

## 2. Recipe collection

- [x] 2.1 Add `searchRecipes` and `recipeLetter` with `RecipeSearchTest` and `RecipeLetterTest` (D6, D7). Verify that every scenario about letters and matching in `specs/mobile/app-recipe-collection` has a passing test.
- [x] 2.2 Add `RecipeListViewModel` with its state and actions, `FakeRecipeRepository` and `RecipeListViewModelTest` (design, "State"). Verify that the tests cover every row of the state table, a reload that keeps the list, and a new load that cancels the running one.
- [x] 2.3 Read Figma 4.1, 4.2, 2.5, 2.6 and Recipe Row (`figma-design-to-code` first), then add `Category.icon`, `RecipeRow`, `RecipeListScreen`, their strings and previews of every state in light and dark (D5, D9). Report any difference between Figma and D9. Verify that `RecipeListScreenUiTest` passes on both platforms and covers the count, letters, search, nothing found, empty, both failure texts and the note after a failed reload.

## 3. Recipe details

- [x] 3.1 Add `parseDescription` with `DescriptionLinksTest` (design, "Links"). Verify that every scenario of "The app recognizes web links only" and "Links in the description open in the browser" that concerns text has a passing test, and a link in brackets too.
- [x] 3.2 Add `RecipeDetailViewModel` with its state, actions and event, and `RecipeDetailViewModelTest` (D11). Verify that the tests cover loading, trying again, a missing recipe, cancelling, deleting, a failed delete, and deleting a recipe that is already gone.
- [x] 3.3 Read Figma 4.3, 4.4, 4.8 and Link Card, then add `LinkCard`, `RecipeDetailScreen`, their strings and previews in light and dark (D9-D11). Report any difference between Figma and the decisions. Verify that `RecipeDetailScreenUiTest` passes on both platforms and covers a full recipe, a recipe with only a name, the opened addresses, the note, the dialog with "A" and "Az", and the disabled delete button.

## 4. Navigation

- [x] 4.1 Add the two routes and `recipesScreens`, bind both ViewModels, wire them in `AppNavigation`, and add the "Receptek" row to the Profil placeholder (design, "Navigation"). Verify that `RecipesNavigationUiTest` passes on both platforms and covers the way in and back, the search text after coming back, and a delete that removes the recipe from the list; and that the existing navigation tests still pass.

## 5. Project docs

- [x] 5.1 Update `mobile/AGENTS.md` (§3 "Decided in `app-recipes-ui`" and "Current state", §5 the sample recipes), `docs/breakdown/OVERVIEW.md` (existing foundations), and the chunks `13-app-recipes-ui.md` (the split and the answered questions), `20-app-recipes-connect.md` (delete the sample recipes, and the deferred dialog text) and `10-app-household-ui.md` (keep the "Receptek" row). Verify that every path and decision they name exists.
- [x] 5.2 Add this change's concepts to `docs/concepts.md` under Wave 3, in Hungarian, one sentence each, in a subsection of their own, "App (`app-recipes-ui`)": ViewModel and `StateFlow`, one-time events, lazy lists, navigation with arguments, test doubles. Use the Wave 3 heading that `be-recipes` adds, or create it if it is missing. Verify that the backend's part of the file is unchanged.

## 6. Final checks

- [x] 6.1 Run the app on the Android emulator and the iOS simulator. Verify on both: Profil → Receptek → a recipe → back; a link opens the browser; a deleted recipe is gone and is back after a restart; dark mode; the largest system text size cuts off no text. On Android also verify that rotation keeps the open recipe.
- [x] 6.2 Verify that `./gradlew build`, `:shared:iosSimulatorArm64Test` and `:shared:connectedAndroidDeviceTest` pass, and that `openspec validate app-recipes-ui --strict` passes.
- [x] 6.3 After the user approves the commits and the push, verify with `gh run view` that the mobile workflow's `android` and `ios` jobs pass.

## Workflow follow-up

- Archive the change and sync `mobile/app-recipe-collection` and `mobile/app-navigation` into the main specs after the user's review.
- Plan `app-recipes-form` next, then `app-recipes-picker` (D1).
