# Design

## Context

`RecipeListScreen` holds the rows and the states of the collection; `AppSheet` wraps Material 3's `ModalBottomSheet`. Behavior is in the specs of this change.

## Goals / Non-Goals

**Goals:**
- `app-assign-ui` opens the picker with one composable call.

**Non-Goals:**
- A general list-choosing sheet.

## Decisions

### Picker (D3-D6, D9)

- `RecipePickerSheet(date, onChoose, onDismiss, viewModel = koinViewModel())` sends `OnShow` when it enters the composition. `RecipePickerContent(state, date, onRetryClick, onChoose)` holds everything inside the sheet, so previews and tests need no window.
- The rows and "Nincs ilyen recept" move from `RecipeListScreen` into a `LazyListScope` function that both use.
- The keyboard's height is the list's bottom padding, as in the collection.

### Sheet (D7, D8)

- `AppSheet` keeps its signature. From 600dp it opens a `Dialog` without the platform's width limit and draws the scrim, the shadow, the paper and the handle itself.
- The content remembers its largest height in a wide window and uses it as its minimum.

## Risks / Trade-offs

- [The window crosses 600dp while a sheet is open, for example on rotation] → The sheet is rebuilt in the other form; state inside the content must be saveable. The search text is.
- [`koinViewModel()` belongs to the screen that opens the sheet] → Reopening shows the earlier list at once and reloads it, which is what D5 wants.
