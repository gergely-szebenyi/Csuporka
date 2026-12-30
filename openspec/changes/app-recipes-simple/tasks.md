# Tasks

Run the Gradle commands from `mobile/`. `app-recipe-form-simple` comes first.

## 1. Rows

- [x] 1.1 Rebuild `RecipeRow` and `recipeRows` (D1, D8). Verify against Figma `28:248` and `26:248`, and with UI tests in both lists: every category in the fixed order, no category, one button with name and categories, six categories with the largest text.

## 2. Collection

- [x] 2.1 Put the two icons into the top bar and remove the count (D2). Verify with UI tests: both open their target, neither is there on an empty collection, and the other states stand at `pageEdge`.
- [x] 2.2 Open the search in the top bar (D3). Verify with UI tests: cursor after the tap, filtering, closing clears, visible after scrolling, and still open without the keyboard after coming back from a recipe.

## 3. Details

- [x] 3.1 Rebuild the details with the ingredient lines (D4, D6, D7). Verify against Figma `28:593` and with UI tests: the order, missing parts, a quantity of 20 characters with the largest text.
- [x] 3.2 Show links only in the text and remove `LinkCard` (D5). Verify with `DescriptionLinksTest` and UI tests, and that the shopping list's links are unchanged.
- [x] 3.3 Update `mobile/AGENTS.md`. Verify that every name it mentions exists.

## 4. Final checks

- [x] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-recipes-simple --strict` pass, and that the app launches on Android and iOS and the screens look as in Figma in light and dark, on a phone, a small phone and a tablet, and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow and archive.
