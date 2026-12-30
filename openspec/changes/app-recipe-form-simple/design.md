# Design

## Context

`RecipeFormFields` and its checks stay as they are; only the order of the problems changes. The delete in `RecipeDetailViewModel` moves to `RecipeFormViewModel`.

## Goals / Non-Goals

**Goals:**
- The details have no delete state, action or event afterwards.

**Non-Goals:**
- A new shared list row: the two folded rows are private to `.recipes`, because `AppListRow` still has its icon in the margin.

## Decisions

### Top bar (D1, D7)

- `CsuporkaIcons` gets `check`, and `AppIconButton` gets `enabled`, which draws the icon pale. The trash uses its `tint` in rust.
- Two actions stand in a `Row` in the bar's existing `action` slot.

### Fields (D2, D3, D4, D5)

- `IngredientHeader` and the note of `GroupLabel` go. `labelNote` of `AppTextField` goes too if nothing else uses it.
- `RecipeFormState` gets `isDescriptionOpen`, so it survives rotation. The tap sets it, and so does a refused save whose first problem is the description. The screen requests the cursor after the field is there.
- `RecipeFormProblems.first` looks at the name, the lines, then the description.
- `CategorySheet` is built like `UnitSheet`, with `CategoryTile`s that call `fields.toggle`.
- The row's value takes a line of its own below the title when both do not fit beside each other, so all six names can be read with large text.

### Deleting (D6, D7, D8)

- The state gets `isDeleteDialogOpen`, `isDeleting`, `hasDeleteFailed` and the saved name for the dialog. `save()` and `delete()` both return while either runs.
- The event `Deleted` leads to `onDeleted`, beside `onClose`. The navigation pops the form and then the recipe's own destination if there is one. In a wide window there is none; there the entry below the form keeps what is open, and a new function in `.panes` clears it.
- The form covers the other screens, so the collection and the planner load again when they come back. `deletions` stays for the pane whose recipe turned out to be gone.

## Risks / Trade-offs

- [The trash stands beside the check, so a tap can miss] → The dialog asks before anything is deleted.
- [On a sheet without a button it may not be clear that the choice is kept] → The tiles change at once, and the row shows the names after closing.
