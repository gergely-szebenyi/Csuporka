# Design

## Context

`ShoppingListScreen` draws the manual items and one group per recipe straight from `ShoppingList`. The ViewModel saves one check mark per item and never lets a load overwrite a mark that is being saved.

## Goals / Non-Goals

**Goals:**
- Merging is pure code, tested without a screen.
- Saving marks keeps its rules for several items at once.

**Non-Goals:**
- A merged item in the domain model or in the contract.

## Decisions

### Merging (D1, D2, D3, D4)

- `MergedShoppingList.kt` in `.shopping` turns a `ShoppingList` into the open rows, the checked rows and the recipes with their counts. A row holds its name, its quantities and the IDs of its items. Rows are grouped by name and check mark.
- The order comes from a comparator for Hungarian names in `.domain`, because common Kotlin has no collator. It compares letter by letter, with "cs", "gy", "sz" and the others as one letter. Equal names fall back to the plain text.

### Check marks (D4)

- `OnCheckedChange` takes the IDs of a row. The marks appear together and are saved one by one through the existing code. A failure takes back only its own item, and several failures of one tap show one toast.

### Folding (D5, D7, D9)

- The open parts belong to the screen, saved with `rememberSaveable`. "Kipipálva" keeps the user's own choice, or none; without a choice it is open only when nothing is left to buy.
- The folded row with the chevron before its name is a component of `.shopping`. The form's `FoldedRow` has another shape (Figma "List Row").
- Row keys stay unique: an item can be in the merged list and under its recipe at the same time.

### Wide window (D8)

- The merged list and the recipes are two lists of rows; the two columns take one each. `groupsInFirstColumn` and `ShoppingDays.kt` go when nothing uses them.

## Risks / Trade-offs

- [A tapped row leaves its place at once] → It stays one tap away under "Kipipálva", and a failed save brings it back.
- [Two spellings of an ingredient, "hagyma" and "vöröshagyma", stay two rows] → The app does not guess (D2).
