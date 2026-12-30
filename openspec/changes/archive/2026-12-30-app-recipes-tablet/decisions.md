# Decisions: app-recipes-tablet

Chunk: app-recipes-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-30 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

A wide window shows two screens side by side, as Figma's tablet frames do: the planner with the shopping list or a recipe, the recipe collection with a recipe, the profile with the notifications. The shopping list alone gets two columns. This is the last change of wave 3.

## Decisions

### D1: Which screens stand side by side

- **Question**: Which screens get a second pane?
- **Decision**: The planner with the shopping list, and with a recipe instead of it when one is open; the recipe collection with an open recipe; the profile with the open notification settings. Every other screen stays alone, at most 600 wide: the forms, the household screens, the sign-in, and a planner without any recipe from today on.
- **Alternatives**: Only the recipes now, the rest later.
- **Why**: This is what Figma draws (see Facts), and one mechanism serves all of them.
- **Depends on**: none

### D2: From which width

- **Question**: When is there room for two panes?
- **Decision**: When the room beside the rail, divided by the text scale, is at least 680dp. Below that the app behaves as on a phone.
- **Alternatives**: From 600dp, where the rail appears, which gives two panes of 250; a fixed 840dp, which leaves out Figma's own 820 frame.
- **Why**: Figma's panes are 370 and 342 wide. Each stays about as wide as a small phone, and a larger text needs more room.
- **Depends on**: none

### D3: How the width is shared

- **Question**: How wide is each pane on a larger screen?
- **Decision**: In Figma's proportion, 370 to 342, and a page inside a pane is still at most 600 wide. A dashed line stands between them.
- **Alternatives**: A first pane of fixed width.
- **Why**: Both panes hold lists of the same kind; neither gains more from the room.
- **Depends on**: D1

### D4: Before anything is open

- **Question**: What stands beside the collection or the profile when nothing is open yet?
- **Decision**: Nothing: the screen stays alone in the middle until the user opens a recipe or the notifications. The arrow in the second pane, and the system's back, close it.
- **Alternatives**: Opening the first recipe by itself; an invitation to choose one, for which Figma has no text; the notifications always open, as Figma 6.1 draws them, with an arrow that leads nowhere.
- **Why**: One rule for all panes, and the arrow that Figma draws has a meaning.
- **Depends on**: D1

### D5: Opening another recipe

- **Question**: What does a tap on another recipe do while one is open?
- **Decision**: It takes the place of the open one. Back then closes the pane; it does not go through the earlier recipes.
- **Alternatives**: A history inside the pane.
- **Why**: The list beside it is the way to the earlier ones.
- **Depends on**: D4

### D6: Resizing and rotating

- **Question**: What happens to the open recipe when the window gets narrow, or wide?
- **Decision**: It stays open: in a narrow window it covers the first screen as on a phone, in a wide one it stands beside it.
- **Alternatives**: Closing it.
- **Why**: Rotating a tablet must not lose the user's place.
- **Depends on**: D2, D4

### D7: Changes beside each other

- **Question**: How does one pane learn what changed in the other?
- **Decision**: After a recipe is deleted, the pane closes and the first screen loads again. A recipe is edited in the form, which covers both, and both load again when it closes. The shopping list beside the planner loads whenever it appears; nothing changes the plan beside it until `app-assign-ui`. A setting saved beside the profile shows on the profile at once.
- **Alternatives**: Repositories that announce changes.
- **Why**: Every screen already loads when it appears.
- **Depends on**: D1

### D8: The shopping list beside the planner

- **Question**: What differs from the tab Bevásárlás?
- **Decision**: It has no wordmark and no button for a new item above it, only its title, as in Figma `60:5094`. Marking and removing work. New items are added on the tab.
- **Alternatives**: Keeping the button.
- **Why**: Figma wins.
- **Depends on**: D1

### D9: The shopping list in two columns

- **Question**: How are the groups shared between two columns?
- **Decision**: When the page is at least 560 wide at the text scale, the first groups go into the first column and the rest into the second, in the same order, split where the columns are most equal. A group is never split. Both columns scroll together. The first group with the manual items starts the first column.
- **Alternatives**: Groups left and right in turn, which breaks the order of the days.
- **Why**: Figma 5.1 for the tablet (`59:2017`) reads down the first column, then the second.
- **Depends on**: none

### D10: Tests

- **Question**: What is tested?
- **Decision**: Unit tests for the room for two panes and for sharing the groups. UI tests in windows of 820 and 393: opening, replacing, closing, deleting, resizing both ways, the planner without recipes. By eye on a tablet emulator in light, dark and with large text, and once on an iPad simulator.
- **Alternatives**: none
- **Why**: `mobile/AGENTS.md` §6.
- **Depends on**: none

## Facts

- Looked at on 2026-12-30, all 820 × 1180: 2.1 `60:5094` (planner and shopping list), 2.3 `60:5745` (empty plan, alone), 2.7 `60:6325` (planner and recipe), 4.1 `62:3571` (collection and recipe), 4.3 `62:4007` (recipe alone), 5.1 `59:2017` (two columns), 6.1 `63:3753`, 6.2 `63:3998` and 7.2 `64:1605` (profile and notifications), 6.3 `63:4227` and 6.4 `63:4314` (alone).
- In `59:2017` the page is 600 wide, each column 280, with 24 between them and 16 after them. In `60:5094` the first pane is 370 wide, the second 342, with a dashed line of 1.5 in `line-2` on its left edge.
- In `59:2017` a link that is too long for its column is cut in the middle of a letter group. The app ends it with "…".
- 4.3 shows a recipe alone although 4.1 shows it beside the collection. The app shows it alone only in a narrow window (D2).

## Out of scope

- Planning beside an open recipe: `app-assign-ui`.
- A keyboard's or a mouse's own shortcuts.

## Deferred

None
