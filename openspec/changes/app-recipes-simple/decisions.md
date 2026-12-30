# Decisions: app-recipes-simple

Chunk: app-recipes-ui
D1, D2, D4, D5 and D6 follow the variants that the user chose on 2026-12-30 (Receptek 4, Egy recept 4 and Recept linkkel 4 in `docs/design/simplify.html`) and their Figma screens. The others were chosen by the agent on 2026-12-30 at the user's standing request: no decision interview, the recommended options, to be corrected later if needed. Not yet reviewed by the user.

## Summary

The recipe collection becomes a plain list of names, each with all its categories below it. Search and "Új recept" are two icons at the top. A recipe's details show the categories, the ingredients and the description, with links only inside the text. The picker of the planner shows the same rows.

## Decisions

### D1: A recipe in the list

- **Question**: What does a row show?
- **Decision**: The recipe's name and below it every category with icon and name. The letters in the margin and the number of recipes are gone.
- **Alternatives**: Only the names; only the first category's icon.
- **Why**: Chosen by the user.
- **Depends on**: none

### D2: Search and new recipe

- **Question**: How are they reached?
- **Decision**: By two icons in the top bar, read as "Keresés" and "Új recept". An empty collection has neither and keeps "Első recept hozzáadása".
- **Alternatives**: The search field always in view.
- **Why**: Chosen by the user; Figma 4.1 and 4.2.
- **Depends on**: none

### D3: The open search

- **Question**: Figma does not draw it. What happens after a tap on the magnifier?
- **Decision**: The search field takes the place of the two icons in the top bar, with the cursor in it and an X after it. The X clears the text and brings the icons back. The field stays open when the user comes back from a recipe. The back arrow leaves the collection as always.
- **Alternatives**: A field below the title that scrolls away; a search screen of its own.
- **Why**: The field stays in reach while the list scrolls, and the list does not move.
- **Depends on**: D2

### D4: The order on the details

- **Question**: What comes after the name?
- **Decision**: The categories, the ingredients, then the description. An ingredient has its quantity first, in a column of its own. The heading "Hozzávalók" is gone.
- **Alternatives**: Keeping the description first, or the heading.
- **Why**: Chosen by the user.
- **Depends on**: none

### D5: Links

- **Question**: Where is a link shown?
- **Decision**: Only where it stands in the description, underlined; a tap opens the browser. The card with "Megnyitás böngészőben" is gone, so a line with only a link stays in the text.
- **Alternatives**: Keeping the card.
- **Why**: Chosen by the user.
- **Depends on**: none

### D6: A recipe with only a link

- **Question**: Does the note about the shopping list stay?
- **Decision**: No.
- **Alternatives**: Keeping it.
- **Why**: Figma 4.4 no longer has it; only what is necessary stays.
- **Depends on**: D5

### D7: Long quantities

- **Question**: A quantity can have 20 characters and the text can be large. How wide is its column?
- **Decision**: As wide as the recipe's widest quantity, at least 76 and at most two fifths of the row; a longer one wraps.
- **Alternatives**: A fixed width of 76.
- **Why**: The names stay in line and nothing is cut off.
- **Depends on**: D4

### D8: The picker

- **Question**: Does the picker change too?
- **Decision**: Yes, it shows the same rows. Its search field stays always in view.
- **Alternatives**: Leaving it for `app-assign-ui`.
- **Why**: Figma 3.1; both lists come from the same code.
- **Depends on**: D1

## Facts

- Figma, looked at on 2026-12-30: 4.1 `28:248`, 4.2 `28:514`, 4.3 `28:593`, 4.4 `28:741`, 3.1 `26:248`; tablet 4.1 `62:3571`, 4.3 `62:4007`.
- Measures: sides 24, in the picker 22; a row is 62 with 9 above and below, 3 between name and categories, category icon 19, 5 to its name, 14 between categories. Ingredient lines are 30, the quantity column 76; 18 above the ingredients, 16 above the description.
- The shopping list uses `parseDescription` too: it shows the text without the lines that hold only a link, and the links below it. (Corrected on 2026-12-30: the plan said that it needs only the links.)
- The sample repository sorts with `recipeLetter`, so that function stays.

## Out of scope

- The form and deleting: `app-recipe-form-simple`, which comes first.
- The links on the shopping list: they change with it.

## Deferred

None
