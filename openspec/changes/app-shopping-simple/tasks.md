# Tasks

Run the Gradle commands from `mobile/`.

## 1. Merging

- [x] 1.1 Add the comparator for Hungarian names (D3). Verify with unit tests: long vowels, letters of several characters, upper and lower case.
- [x] 1.2 Add `MergedShoppingList.kt` (D1, D2, D4). Verify with unit tests: joined quantities, a partly bought ingredient in both lists, manual items at the end and never merged, the counts per recipe.
- [x] 1.3 Let the ViewModel check several items with one tap. Verify with unit tests: all marks at once, one failure of two, two failures with one toast, a load meanwhile.

## 2. Screen

- [x] 2.1 Build the merged list and "Kipipálva" (D5, D6, D9). Verify against Figma `27:248` and `27:444` and with UI tests: folded with its number, open when everything is checked, the choice of the user is kept, removing manual items.
- [x] 2.2 Build "Receptek szerint" (D7). Verify with UI tests: the counts, checking one ingredient there, a recipe with a link and one without anything.
- [x] 2.3 Remove the dates and rebuild the columns (D8), with `pageEdge` on the sides. Verify against Figma `59:2017` and with UI tests in both widths and beside the planner.
- [x] 2.4 Remove what is no longer used and update `mobile/AGENTS.md`. Verify that every name it mentions exists.

## 3. Final checks

- [x] 3.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-shopping-simple --strict` pass, and that the app launches on Android and iOS and the screen looks as in Figma in light and dark, on a phone, a small phone and a tablet, and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow and archive.
