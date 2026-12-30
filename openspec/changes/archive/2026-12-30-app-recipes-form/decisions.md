# Decisions: app-recipes-form

Chunk: app-recipes-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-29 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The user can add a recipe and edit an existing one. One form serves both: name, description, ingredient lines and categories, and only the name is required. This is the second of the three changes of `app-recipes-ui` (D1 there); recipes are still kept in memory until `app-recipes-connect`.

## Decisions

### D1: Ways to the form

- **Question**: Where does the form open from?
- **Decision**: "Új recept" in the collection's top bar (Figma 4.1), "Első recept hozzáadása" on the empty collection (Figma 4.2) and the pencil on a recipe's details (Figma 4.3), announced as "Recept szerkesztése".
- **Alternatives**: "Új recept" on the empty collection too.
- **Why**: The three places Figma has. On the empty collection the big button is enough, so the top bar stays without it there, as in 4.2.
- **Depends on**: none

### D2: The form covers the tabs

- **Question**: Are the bottom bar and the rail visible while the form is open?
- **Decision**: No. The form is a task with an X and "Mentés", as Figma 4.5 draws it on every size.
- **Alternatives**: Keeping the bar, which lets a tap on a tab leave the form half filled.
- **Why**: Figma, and the keyboard needs the space.
- **Depends on**: none

### D3: When errors appear

- **Question**: When does the form check, and when is "Mentés" inactive?
- **Decision**: "Mentés" is active when the form opens. Tapping it checks the form; if something is wrong, the errors appear at the fields, the screen moves to the first one, and "Mentés" stays inactive until everything is fixed. From then on the errors follow the typing.
- **Alternatives**: An inactive "Mentés" from the start, which does not say what is missing; errors while the user is still typing for the first time.
- **Why**: It leads to exactly the state of Figma 4.7.
- **Depends on**: none

### D4: Ingredient lines

- **Question**: How are ingredient lines entered?
- **Decision**: A new recipe starts with one empty line, as in Figma 4.7. "Hozzávaló" adds a line and puts the cursor in its quantity; the X removes a line. Lines left completely empty are not saved and are not errors. In a started line all three cells are required: the missing ones get the red border, and under the line stands "Töltsd ki mindhárom mezőt, vagy töröld a sort." With 50 lines the button is inactive. Lines cannot be moved.
- **Alternatives**: Dropping unfinished lines without a word; an optional quantity or unit, which the contract does not allow; dragging lines into another order.
- **Why**: `domain-recipe`, "Ingredient lines", requires all three. Nothing the user typed may disappear silently.
- **Depends on**: D3

### D5: Unit picker

- **Question**: How is the unit chosen, when Figma draws a text cell?
- **Decision**: The cell looks as in Figma, and tapping it opens a bottom sheet titled "Egység" with the 11 units as tiles in the look of the Category Option. A tap chooses and closes the sheet. A new line has no unit.
- **Alternatives**: A drop-down menu, which has no Figma look; a preset unit such as db, which would be saved by mistake.
- **Why**: The unit is a fixed list (`core-domain-model` D21). All units fit on the sheet without scrolling.
- **Depends on**: D4

### D6: Too long texts

- **Question**: What happens above the limits (name 100, description 5000, quantity 20, ingredient name 100)?
- **Decision**: The field accepts the text, and "Mentés" shows an error: "Legfeljebb 100 karakter lehet." with the field's limit. For a line: "A mennyiség legfeljebb 20 karakter lehet." or "A hozzávaló neve legfeljebb 100 karakter lehet."
- **Alternatives**: Refusing characters above the limit, which cuts pasted text without a word.
- **Why**: The rules come from the contract's validator, so there is no second copy of the limits in the app.
- **Depends on**: D3

### D7: Leaving the form

- **Question**: What do the X and back do?
- **Decision**: Without changes they close the form. With changes they ask first: "Elveted a változtatásokat?", "Amit most beírtál, nem mentjük el.", buttons "Folytatom" and "Elvetem". The same goes for Android's back and the iOS back swipe.
- **Alternatives**: Closing at once, as the design's "cancels a task" could be read; keeping a draft.
- **Why**: A long description is a lot of typing to lose with one tap. The dialog is not in Figma.
- **Depends on**: none

### D8: After saving

- **Question**: What does the user see after "Mentés"?
- **Decision**: The form closes and the user is back where it was opened: a new recipe is in the collection, an edited one shows its new content on its details. For this, the details now load every time they are shown, like the collection, and keep the earlier content meanwhile. If such a reload fails, the earlier content stays without a message; a recipe that is gone shows "Ez a recept már nincs meg".
- **Alternatives**: Opening the new recipe's details; passing the saved recipe back between the screens.
- **Why**: One rule for every screen: what is shown is freshly loaded. It replaces the second half of `app-recipes-ui` D8.
- **Depends on**: none

### D9: Failed saving

- **Question**: What happens when saving fails?
- **Decision**: The form stays with everything in it, and a rust note at its top says "Nem sikerült menteni a receptet. Próbáld újra.", or for an edited recipe that no longer exists "Ezt a receptet közben valaki törölte, ezért nem tudjuk menteni." While saving runs, "Mentés" is inactive.
- **Alternatives**: A toast, whose duration is not decided yet.
- **Why**: The same pattern as the failed delete.
- **Depends on**: none

### D10: Opening a recipe for editing

- **Question**: Where does the form get the recipe?
- **Decision**: It loads it by its ID when it opens, with the loading, failed and "már nincs meg" states of the details. "Mentés" appears when the recipe is loaded. The form does not load again on return.
- **Alternatives**: Passing the recipe from the details, which may be old.
- **Why**: Last write wins (`domain-household`), so the form should start from the newest version.
- **Depends on**: none

### D11: Spaces

- **Question**: Are spaces around the texts kept?
- **Decision**: The form removes spaces and line breaks from both ends of every text before it checks and saves. The description keeps those inside.
- **Alternatives**: Sending the text as typed.
- **Why**: Phone keyboards add a space after a suggested word. The contract stores what it gets.
- **Depends on**: none

### D12: Where the typed text lives

- **Question**: What survives rotation and what does not?
- **Decision**: The ViewModel holds the fields, so rotation and dark mode changes keep them. If Android stops the app in the background, the typed text is lost.
- **Alternatives**: Saving the form in the saved state, with its own serialization.
- **Why**: Simple; can be added if it turns out to matter.
- **Depends on**: none

### D13: Design components

- **Question**: What is new in the design system and what stays in the feature?
- **Decision**: Input Cell, Ingredient Row and Header, and Category Option stay in `.recipes`, as the chunk says. `AppTextField` gets the lighter part of the label ("(nem kötelező)") and keyboard options. The category tiles keep Figma's 93 width and wrap; a tile grows when its text needs more. Labels in the 62 wide cells shrink to fit.
- **Alternatives**: A fixed grid of three, which Figma itself does not keep on the small phone.
- **Why**: Large system text must not be cut off (`app-design-system`).
- **Depends on**: none

### D14: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Unit tests for the form's rules, the ViewModel and the in-memory repository; `*UiTest`s for the form's states and for adding and editing through the navigation.
- **Alternatives**: Unit tests only.
- **Why**: `mobile/AGENTS.md` §6.
- **Depends on**: none

## Facts

- Figma: 4.5 `28:852`, 4.6 `28:1008`, 4.7 `28:1146`; small phone `57:7521`; Input Cell `8:72`, Ingredient Row `8:73`, Ingredient Header `8:83`, Category Option `8:100`. Read on 2026-12-29.
- Figma's "Mentés" is 44 high; the design system's Small button is 40 with a 48 touch area, and is used as it is.
- The contract's `validateRecipe` gives `REQUIRED`, `TOO_LONG` and `TOO_MANY` with the paths `name`, `description`, `ingredients[i].quantity`, `ingredients[i].name`. A missing unit cannot be expressed in the request, so the form checks that itself.
- Back handling uses `navigationevent-compose`, which `navigation-compose` already brings in. It is still declared in `:shared`, in the same version (1.1.0): the common metadata compilation, which only the full build runs, does not see it otherwise.

## Out of scope

- The recipe picker and the two columns on a tablet: `app-recipes-picker`.
- The real data source: `app-recipes-connect`.

## Deferred

- None.
