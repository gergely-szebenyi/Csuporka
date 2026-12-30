# Design

## Context

`app-recipe-form-simple` comes first and takes the delete out of the details. The ViewModels and the repository do not change here.

## Goals / Non-Goals

**Goals:**
- The collection and the picker keep sharing `recipeRows`.

**Non-Goals:**
- Sharing the ingredient line with the shopping list, whose rows have a check mark and get their own change.

## Decisions

### Rows (D1, D8)

- `RecipeRow` loses `letter` and shows the categories in a `FlowRow`. `recipeRows` gets the side inset: `pageEdge` in the collection, `space22` on the sheet. The picker's empty, loading and failed states take the same inset as `startInset`.
- `recipeLetter` stays for the sample repository's order.

### Search (D2, D3)

- `AppBackTopBar` gets an optional slot that fills the room between the arrow and the action. The collection puts `AppSearchField` there while the search is open.
- Whether it is open belongs to the screen like the query, saved with `rememberSaveable`. The field gets the cursor only after the tap on the icon, not when the user comes back.
- When the collection becomes empty, the search closes.

### Details (D4, D5, D6, D7)

- An ingredient line is a private composable of the details; the quantity's width is measured once for the recipe with a `TextMeasurer`.
- `LinkCard` and its texts go. The details show the whole description with the places from `findLinks`. The shopping list keeps the text without link lines and the links below it, from `takeLinksApart`, which replaces `parseDescription`.
- `AppShoppingItem` always has its check mark now, because the details were the only place without it.
- A link stays a `LinkAnnotation.Url`, which screen readers find in the text.

## Risks / Trade-offs

- [A link in the text is a smaller target than the button was] → The user chose it, and the shopping list keeps its larger link.
- [With very large text the field in the top bar shows only a few characters] → It scrolls sideways while typing, and the placeholder may wrap.
