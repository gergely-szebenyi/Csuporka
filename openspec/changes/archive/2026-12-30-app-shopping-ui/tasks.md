# Tasks

## 1. Data and logic

- [x] 1.1 Extend `ShoppingList`; add `ShoppingListRepository` and `InMemoryShoppingListRepository`. Verify with unit tests for D3, D4 and the limit of 100.
- [x] 1.2 Add `ShoppingListViewModel`. Verify with unit tests: loading, quick taps, failed marks, a load during a mark, adding and removing.

## 2. Screen

- [x] 2.1 Add `ShoppingListScreen` and `NewItemSheet` in place of the placeholder. Verify with `ShoppingListScreenUiTest` and `ShoppingNavigationUiTest` on both platforms, and against Figma `27:248` and `27:659`.

## 3. Docs

- [x] 3.1 Update `mobile/AGENTS.md`, the chunk files and `docs/concepts.md`.

## 4. Final checks

- [x] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-shopping-ui --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.
