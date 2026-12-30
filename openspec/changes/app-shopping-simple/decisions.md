# Decisions: app-shopping-simple

Chunk: app-shopping-ui
D1, D3, D5, D7 and D8 follow the variant that the user chose on 2026-12-30 (Bevásárlás 4 in `docs/design/simplify.html`) and its Figma screens. The others were chosen by the agent on 2026-12-30 at the user's standing request: no decision interview, the recommended options, to be corrected later if needed. Not yet reviewed by the user.

## Summary

The shopping list becomes one list in alphabetical order, in which the same ingredient of several recipes is one row. What is bought moves under "Kipipálva". Below it "Receptek szerint" lists the recipes, each folded, with how much of it is already bought. Nothing changes in the backend: the app merges the items.

## Decisions

### D1: One merged list

- **Question**: How are the items shown?
- **Decision**: Ingredients with the same name are one row, with their quantities joined as "400 g + 400 g" in the order of the recipes. Manual items stand after the ingredients, each in its own row.
- **Alternatives**: Adding the quantities up; keeping the groups by recipe.
- **Why**: Chosen by the user. Quantities are free text ("1/2"), so they cannot always be added.
- **Depends on**: none

### D2: The same name

- **Question**: When are two names the same?
- **Decision**: When they differ only in upper and lower case or in the spaces around them. The first one's spelling is shown. A manual item is never merged.
- **Alternatives**: Ignoring accents too; merging similar names.
- **Why**: "Tejföl" and "tejföl" are the same, but the app must not guess more.
- **Depends on**: D1

### D3: Order

- **Question**: In what order do the ingredients stand?
- **Decision**: By the Hungarian alphabet, in which a long vowel counts as its short pair. Manual items keep the order in which they were added.
- **Alternatives**: The order of the recipes.
- **Why**: Chosen by the user; Figma 5.1.
- **Depends on**: D1

### D4: Checking a merged row

- **Question**: What does a tap do, and what if only one recipe's part is bought?
- **Decision**: A tap checks every item in the row. Checked and unchecked items never share a row: when only one part is bought, the list shows the quantity that is missing, and "Kipipálva" the part that is bought.
- **Alternatives**: Keeping the whole quantity on the list until every part is bought.
- **Why**: The list always says what still has to be bought.
- **Depends on**: D1

### D5: "Kipipálva"

- **Question**: Where do checked items go?
- **Decision**: Into a folded part below the list, with the number of its rows. It is not there while nothing is checked. When everything is checked, it is open (Figma 5.2), unless the user folds it.
- **Alternatives**: Leaving checked items in their place.
- **Why**: Chosen by the user.
- **Depends on**: D1

### D6: Removing checked manual items

- **Question**: Figma does not draw "Kipipáltak törlése". Does it stay?
- **Decision**: Yes, at the end of the open "Kipipálva", while it has a manual item. Its text becomes "Kipipált saját tételek törlése".
- **Alternatives**: Dropping it.
- **Why**: Without it a manual item could never be removed. The new text says that ingredients stay.
- **Depends on**: D5

### D7: "Receptek szerint"

- **Question**: What can be seen of the recipes?
- **Decision**: One folded row per recipe with "2/5 megvan". An open one shows its own ingredients, which can be checked one by one. A recipe without ingredients says "link" when its description has one, and nothing otherwise; open, it shows its description and links as today. The recipe's days are gone.
- **Alternatives**: Keeping the days beside the names.
- **Why**: Chosen by the user; the planner shows the days.
- **Depends on**: D1

### D8: Dates and wide windows

- **Question**: What happens to the title's dates and to the two columns?
- **Decision**: The dates are gone. In a wide window the merged list with "Kipipálva" is the first column and "Receptek szerint" the second.
- **Alternatives**: Columns of equal length, as today.
- **Why**: Figma 5.1 on the phone and on the tablet.
- **Depends on**: D5, D7

### D9: What stays open

- **Question**: How long is an opened part open?
- **Decision**: While the user moves between the tabs and turns the phone. A new start begins folded.
- **Alternatives**: Saving it on the phone.
- **Why**: The folded list is the simple one; nothing has to be stored.
- **Depends on**: D5, D7

### D10: Long quantities

- **Question**: What if the joined quantities do not fit beside the name?
- **Decision**: They stand below it, when not even the longest word of the name fits beside them. The same holds for the value of a folded row.
- **Alternatives**: Cutting the quantity off.
- **Why**: Found while building; Figma draws only short quantities, and every quantity must be readable.
- **Depends on**: D1

## Facts

- Figma, looked at on 2026-12-30: 5.1 `27:248`, 5.2 `27:444`, 5.3 `27:659`; tablet 5.1 `59:2017`.
- Measures: sides 24; a folded row is 48 high with a chevron of 18 before the name and 8 between them; 8 above "Kipipálva", 24 above "Receptek szerint"; an item's row is 40 in Figma and 48 in the app (`app-shopping-ui`).
- The app gets the items with their recipe and the check marks one by one, so a merged row saves one mark per item.
- The contract limits ingredient names, but not their case or their number of uses.

## Out of scope

- Planning a recipe from the list, and the backend's generation of the list.
- The sheet for a new item.

## Deferred

None
