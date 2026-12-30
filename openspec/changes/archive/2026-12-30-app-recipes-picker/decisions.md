# Decisions: app-recipes-picker

Chunk: app-recipes-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-29 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The app gets the sheet "Mit főzzünk?", on which the user chooses a recipe for a day. This change builds and tests the sheet; `app-assign-ui` opens it from the planner. Sheets also get their tablet look: a card in the middle of the window.

## Decisions

### D1: Two columns become a change of their own

- **Question**: Does this change also show the list and the details side by side on a tablet, as `app-recipes-ui` D1 planned?
- **Decision**: No. That is a fourth change, `app-recipes-tablet`, done before wave 3 ends.
- **Alternatives**: Both in one change.
- **Why**: They share no code, and the planner needs only the picker.
- **Depends on**: none

### D2: No way in yet

- **Question**: How does the user reach the picker in this change?
- **Decision**: They don't. `app-assign-ui` opens it from an empty day. Until then only previews and tests show it.
- **Alternatives**: A temporary button on the Tervező placeholder.
- **Why**: `app-planner-ui` replaces that placeholder next.
- **Depends on**: none

### D3: What the sheet shows

- **Question**: What is on the sheet?
- **Decision**: As in Figma 3.1: the day's date, "Mit főzzünk?", the search field, and the recipe rows with letters over the margin line. The header and the search field stay in place while the rows scroll. The caller gives the date as finished text. The chain on recipes with a link is left out, as in `app-recipes-ui` D5.
- **Alternatives**: The sheet formats the date itself.
- **Why**: The planner formats dates anyway.
- **Depends on**: none

### D4: Choosing

- **Question**: What does a tap on a recipe do?
- **Decision**: It gives the recipe to the caller at once, with no confirming button. The caller closes the sheet or shows the next step (Figma 3.2).
- **Alternatives**: Selecting a row first, then a button.
- **Why**: Figma 3.1 has no button.
- **Depends on**: none

### D5: Search and loading

- **Question**: How do search and loading work?
- **Decision**: As in the collection (`app-recipes-ui` D6-D9, D19): same search rules, order, letters, texts and failed states, loaded each time the sheet opens. The search text starts empty each time. There is no pulling down, because that gesture closes the sheet.
- **Alternatives**: Keeping the last search text.
- **Why**: Each opening is a new choice, for another day.
- **Depends on**: D3

### D6: No recipes yet

- **Question**: What does the sheet show in a household without recipes?
- **Decision**: The collection's empty state without its button, and no search field.
- **Alternatives**: The button "Első recept hozzáadása", which leads to a form in another tab.
- **Why**: What happens to the chosen day after adding a recipe belongs to `app-assign-ui`.
- **Depends on**: D3

### D7: Sheets on a tablet

- **Question**: How does a sheet look in a wide window?
- **Decision**: From 600dp every `AppSheet` is a card in the middle of the window (Figma `61:3654`): 520 wide, all corners rounded, with the handle. A tap outside, back, and the handle for screen readers close it; it cannot be dragged. It appears and disappears without an animation. The unit sheet of the recipe form changes with it.
- **Alternatives**: Only the picker as a card; a bottom sheet on tablets too.
- **Why**: Figma draws it so. Figma gives no animation for the card.
- **Depends on**: none

### D8: Height

- **Question**: How high is the sheet?
- **Decision**: On a phone it always fills the height a sheet can have. On a tablet the card is as high as its content, up to the window, and does not get lower while the user searches.
- **Alternatives**: Following the number of results.
- **Why**: The search field would move under the user's finger.
- **Depends on**: D7

### D9: Code

- **Question**: What is shared with the collection?
- **Decision**: The rows, the "nothing found" text and `RecipeListViewModel`. The sheet is `RecipePickerSheet` in `.recipes`, with the parameters date, on choose and on dismiss.
- **Alternatives**: A ViewModel of its own.
- **Why**: Both load the same list in the same way.
- **Depends on**: D5

### D10: Tests

- **Question**: What is tested?
- **Decision**: `*UiTest`s for the picker (choosing, searching, the states) and for both forms of `AppSheet`. The ViewModel, search and letters already have unit tests.
- **Alternatives**: none
- **Why**: `mobile/AGENTS.md` §6.
- **Depends on**: none

## Facts

- Figma 3.1: `26:248`, dark `26:1355`, small phone `57:2049`, tablet `61:3654`, tablet dark `61:4006`. The light phone and both tablet frames were looked at on 2026-12-29.
- Card on the tablet: 520 wide, `radius/2xl`, 10 above and 22 below the content.
- The sheet's search field is 12 below the title with 22 at the sides; the list starts 6 below it.

## Out of scope

- Opening the picker, "Hány napra?" (3.2) and saving the choice: `app-assign-ui`.
- List and details side by side: `app-recipes-tablet` (D1).
- The real data source: `app-recipes-connect`.

## Deferred

None
