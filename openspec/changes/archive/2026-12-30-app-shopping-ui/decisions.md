# Decisions: app-shopping-ui

Chunk: app-shopping-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-30 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The Bevásárlás tab shows the ingredients of the recipes planned for today and the next six days, grouped by recipe, with the household's own items above them.

## Decisions

### D1: One change

- **Question**: Is the chunk split?
- **Decision**: No. The tablet layout is the only part that waits (D11).
- **Alternatives**: Splitting off the manual items.
- **Why**: The user asked for bigger steps on 2026-12-30.
- **Depends on**: none

### D2: Which days, and when the list is made

- **Question**: What does the list cover, and is there a button that generates it?
- **Decision**: Today and the next six days, from the backend. There is no button: asking for the list brings it up to date with the plan, when the screen appears and when it is pulled down.
- **Alternatives**: A "Lista készítése" button.
- **Why**: `design.html` says the seven visible days are decided, and Figma has no such button. `be-shopping` has to build it this way.
- **Depends on**: none

### D3: What an update keeps

- **Question**: What happens to check marks and manual items?
- **Decision**: An ingredient that is still planned and unchanged keeps its check mark. A changed one is a new, unchecked item. Manual items always stay.
- **Alternatives**: Clearing the marks.
- **Why**: Changing Friday's lunch must not undo what is already in the basket. The final rule is `be-shopping`'s.
- **Depends on**: D2

### D4: A recipe planned for several days

- **Question**: How is it shown?
- **Decision**: Once, with its days in the margin: neighbouring days as "V–H", others as "H, Sze". The quantities are not multiplied.
- **Alternatives**: Once per day.
- **Why**: Figma 5.1. Figma writes the first day in lower case ("szo") and the others not; the app writes "Szo".
- **Depends on**: none

### D5: Checking an item

- **Question**: Does the mark wait for the backend?
- **Decision**: No. It is shown at once. If saving fails, it is taken back and a toast says so.
- **Alternatives**: Waiting for the answer.
- **Why**: In a shop with a weak signal the list has to react. It settles the open question of `app-shopping-connect`.
- **Depends on**: none

### D6: A recipe without ingredients

- **Question**: What stands under its name?
- **Decision**: "Nincs hozzávalólista." and its description. Each link of the description can be opened. Such a recipe has nothing to check.
- **Alternatives**: Only the description.
- **Why**: Figma 5.1.
- **Depends on**: none

### D7: Adding an item by hand

- **Question**: Figma has no design for it. How does it work?
- **Decision**: A small honey button "Új tétel" in the top bar opens a sheet with one field, "Mit kell venni?", and "Hozzáadás". The items form the first group, "Saját tételek", without days. The text is 1-100 characters after trimming.
- **Alternatives**: A field at the end of the list; items after the recipes.
- **Why**: It is the pattern of "Új recept", it is always within reach, and a new item is seen at once.
- **Depends on**: none

### D8: Removing manual items

- **Question**: Manual items do not leave with the plan, and at most 100 fit. How do they go?
- **Decision**: When one is checked, "Kipipáltak törlése" stands under the group and deletes the checked ones, without asking.
- **Alternatives**: Swiping one item; asking first.
- **Why**: Otherwise the list fills up. Only what is already checked goes.
- **Depends on**: D7

### D9: Empty list

- **Question**: When is Figma 5.3 shown?
- **Decision**: When there is neither a planned recipe nor a manual item. Its button selects the Tervező tab.
- **Alternatives**: Also above manual items.
- **Why**: With an item on it the basket is not empty.
- **Depends on**: D7

### D10: Loading, failing, refreshing

- **Question**: How does the screen load?
- **Decision**: As the planner does. Until the first list arrives the title has no date and nothing can be added.
- **Alternatives**: none
- **Why**: One behavior in the whole app.
- **Depends on**: none

### D11: Tablet

- **Question**: What does a wide window show?
- **Decision**: The phone layout, at most 600 wide. Two columns, and the list beside the planner (Figma `60:5094`), come at the end of wave 3 with the recipes' tablet layout, `app-recipes-tablet`.
- **Alternatives**: Now.
- **Why**: The user agreed on 2026-12-30 that the missing screens come first.
- **Depends on**: D1

## Facts

- Figma: 5.1 `27:248`, 5.2 `27:444`, 5.3 `27:659`; dark `27:744`, `27:776`, `27:808`. The light frames 5.1 and 5.3 were read on 2026-12-30.
- `domain-shopping-list`: at most 100 manual items, one line of 1-100 characters.

## Out of scope

- The real data source: `app-shopping-connect`.

## Deferred

None
