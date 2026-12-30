# Design

## Context

The planner has the pattern: repository interface, in-memory repository, ViewModel, Root and Screen. Behavior is in the spec of this change.

## Goals / Non-Goals

**Goals:** `app-shopping-connect` replaces one class.

**Non-Goals:** guessing the contract's shopping types.

## Decisions

- `ShoppingList(from, to, recipes, items)`: a recipe without ingredients has no item, so the planned recipes are listed on their own, with description and days.
- `InMemoryShoppingListRepository` builds the list from `PlanRepository` and `RecipeRepository` at each call and reuses the item of the same recipe and ingredient.
- The ViewModel keeps the saved list and the check marks still being saved apart, and shows the two together. The marks of one item are saved one after the other. A load that was running when a change was saved starts again, because its answer may be older.
- Removing sends the IDs the user saw checked, not "all checked ones", so an item another member checks meanwhile stays.
- Failures of a tap are Events shown as toasts; a failed "Hozzáadás" stays on the sheet.
- `AppGroupHeader` wraps long days instead of cutting them, and reads full day names aloud. `AppToastHost` takes a smaller bottom offset above the Bottom Nav.

## Risks / Trade-offs

- [Check marks are lost when the app closes] → Only until `app-shopping-connect`.
