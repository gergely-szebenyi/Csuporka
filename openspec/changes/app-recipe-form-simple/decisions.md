# Decisions: app-recipe-form-simple

Chunk: app-recipes-ui
D1, D2, D4 and D6 follow the variant that the user chose on 2026-12-30 (Recept szerkesztése 6 in `docs/design/simplify.html`) and its Figma screens. The others were chosen by the agent on 2026-12-30 at the user's standing request: no decision interview, the recommended options, to be corrected later if needed. Not yet reviewed by the user.

## Summary

The recipe form gets its simplified layout: the name and the ingredients are there at once, the description and the categories are one tap away. Saving is a check icon at the top. Deleting a recipe moves from its details to the form, as a trash icon beside the check.

## Decisions

### D1: Saving and deleting

- **Question**: Where are the two actions?
- **Decision**: At the end of the top bar: a red trash icon and a check icon, read as "Recept törlése" and "Mentés". The trash is there only while an existing recipe is edited. The details have no delete any more.
- **Alternatives**: "Mentés" as a text or a button; the delete at the bottom of the form.
- **Why**: Chosen by the user.
- **Depends on**: none

### D2: The order of the fields

- **Question**: What does the form show, and in which order?
- **Decision**: Name, ingredients, description, categories. The captions above the ingredient cells and the notes "(nem kötelező)" are gone.
- **Alternatives**: Keeping the captions.
- **Why**: Figma 4.5. An empty line says what belongs in it: "–", "–" and "pl. liszt". Screen readers still get each cell's name.
- **Depends on**: none

### D3: Opening the description

- **Question**: What happens after a tap on "Leírás"?
- **Decision**: The row turns into the text field, in the same place, with the cursor in it. It stays a field until the form closes. A folded row shows the beginning of the description in one line.
- **Alternatives**: A sheet; a screen of its own; folding again when the cursor leaves.
- **Why**: Figma 4.6. A field that folds by itself would move the form while the user types.
- **Depends on**: D2

### D4: Choosing the categories

- **Question**: What happens after a tap on "Kategóriák"?
- **Decision**: A sheet with the six tiles opens. Each tap counts at once and the sheet stays open, because a recipe can have several. The row shows the chosen names.
- **Alternatives**: Unfolding the tiles in the form; a sheet with a "Kész" button.
- **Why**: The unit is chosen on the same kind of sheet. Figma draws only the row and keeps the tiles for this step.
- **Depends on**: D2

### D5: Errors in the folded description

- **Question**: What if the description is too long when the user saves?
- **Decision**: The field unfolds with its error. The first problem from the top is brought into view: name, ingredients, description.
- **Alternatives**: An error on the folded row.
- **Why**: An error belongs where it can be fixed.
- **Depends on**: D2, D3

### D6: Asking before the delete

- **Question**: Does the delete still ask?
- **Decision**: Yes, with the same dialog (Figma 4.8). It is the only question, also when the form has unsaved changes.
- **Alternatives**: Asking about the changes as well.
- **Why**: Who deletes a recipe has no use for its unsaved changes.
- **Depends on**: D1

### D7: While the delete runs, and when it fails

- **Question**: What does the form show?
- **Decision**: Both icons are disabled while deleting or saving. After a failure they work again, and "Nem sikerült törölni a receptet. Próbáld újra." stands at the top of the form, where a failed save is told.
- **Alternatives**: A toast.
- **Why**: The form already has a place for this.
- **Depends on**: D1

### D8: After the delete

- **Question**: Where does the user get?
- **Decision**: To the screen the recipe was opened from: the collection or the planner. In a wide window the recipe's pane closes too.
- **Alternatives**: Always the collection.
- **Why**: As before; the details of a deleted recipe would only say that it is gone.
- **Depends on**: D1

## Facts

- Figma, looked at on 2026-12-30: 4.5 `28:852`, 4.6 `28:1008`, 4.7 `28:1146`, 4.8 `28:1290`, 4.9 `110:5281`; tablet 4.9 `118:25070`.
- Measures of 4.9: sides 24, 24 above the first field, 16 between fields, 8 between ingredient rows, 14 above the folded rows, a folded row at least 54 with a line below and a chevron of 18, 4 between the two icon buttons. The check icon is `Icon/check` `108:448`.
- Figma does not draw the opened category sheet, nor the form while it saves or deletes.

## Out of scope

- The collection, the details' layout and the recipe picker: `app-recipes-simple`.
- `AppListRow` with its icon in the margin: it changes with the profile.

## Deferred

None
