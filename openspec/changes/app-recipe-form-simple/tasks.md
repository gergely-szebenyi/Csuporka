# Tasks

Run the Gradle commands from `mobile/`.

## 1. Shared parts

- [x] 1.1 Add the check icon from Figma `108:448` and `enabled` to `AppIconButton`. Verify with a UI test that a disabled button ignores taps and is announced as disabled, and with a preview in both color modes.

## 2. Form

- [x] 2.1 Rebuild the form's top bar and the order of its fields, and remove the captions and notes (D1 without deleting, D2). Verify against Figma `28:852` and `28:1146`, and update `RecipeFormScreenUiTest`.
- [x] 2.2 Fold the description (D3, D5). Verify with tests: one line when folded, cursor after the tap, unfolded by its error, still unfolded after a rotation, and the order of the problems.
- [x] 2.3 Add the category row and its sheet (D4). Verify with UI tests: choosing, clearing, the sheet stays open, the row's text in the fixed order, all six names with the largest text.

## 3. Deleting

- [x] 3.1 Move the delete from the details to the form (D1, D6, D7). Verify with `RecipeFormViewModelTest` and `RecipeFormScreenUiTest`: confirmed, cancelled with changes, failed, already gone, no saving meanwhile, no trash on a new recipe; and that the details have no delete left.
- [x] 3.2 Lead back after the delete (D8). Verify with `RecipesNavigationUiTest`: from the collection, from the planner, and with the recipe in a pane.
- [x] 3.3 Update `mobile/AGENTS.md`. Verify that every name it mentions exists.

## 4. Final checks

- [x] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-recipe-form-simple --strict` pass, and that the app launches on Android and iOS and the form looks as in Figma in light and dark, on a phone, a small phone and a tablet, and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow and archive. `app-recipes-simple` follows.
