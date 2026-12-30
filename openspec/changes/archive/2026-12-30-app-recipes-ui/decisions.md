# Decisions: app-recipes-ui

Chunk: app-recipes-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-29 at the user's request: the user asked for the plan with the recommended options, without a decision interview, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The user can open the household's recipe collection from the Profil tab, search it, open a recipe, open its links in the browser and delete it. Until `app-recipes-connect` adds the backend, the app shows 14 sample recipes that live in memory, so the screens can be tried on both platforms now. This is the first of three changes; adding and editing recipes comes next.

## Decisions

### D1: Three changes

- **Question**: Is the chunk one OpenSpec change or several?
- **Decision**: Three, in this order:
  1. `app-recipes-ui` (this one): the collection, search, the recipe's details, deleting.
  2. `app-recipes-form`: adding and editing a recipe (Figma 4.5-4.7), with the unit picker, and the buttons that lead there.
  3. `app-recipes-picker`: the recipe picker sheet for `app-assign-ui` (Figma 3.1), and list and details side by side on a tablet (Figma 4.1, Tablet).
- **Alternatives**: One change for the whole chunk; the form first.
- **Why**: The user prefers small changes. This part is the shortest way to something that can be tapped through, and it sets the pattern (ViewModel, repository, tests) for every later screen.
- **Depends on**: none

### D2: Sample recipes in the app

- **Question**: What do the screens show before the backend is connected?
- **Decision**: A `RecipeRepository` implementation that holds 14 sample recipes in memory, bound in Koin in every build. Deleting works until the app is closed; the next start shows all 14 again. `app-recipes-connect` deletes the class and binds the real one.
- **Alternatives**: Sample recipes only in tests, so the screens could not be tried before wave 5; only in `local` builds, which leaves the other builds without any repository.
- **Why**: The user wants to tap through the app soon. It sits behind the repository interface, so it is not the fake API layer that the breakdown rules out: no fake HTTP, no fake responses.
- **Depends on**: none

### D3: Way in

- **Question**: How does the user reach the collection before the profile screen exists?
- **Decision**: The Profil placeholder gets one row, "Receptek", with the book icon, below its label. `app-household-ui` replaces the placeholder with the real profile (Figma 6.1), which has the same row with the recipe count.
- **Alternatives**: Building part of the profile screen here; showing the collection as the Profil tab's first screen.
- **Why**: The smallest temporary step that ends in the right place.
- **Depends on**: none

### D4: Buttons of the next change

- **Question**: What happens to "Új recept", "Első recept hozzáadása" and the pencil, which lead to the form?
- **Decision**: This change leaves them out. `app-recipes-form` adds them together with the form.
- **Alternatives**: Showing them disabled, or with a "coming soon" message.
- **Why**: No control in the app does nothing.
- **Depends on**: D1

### D5: List row

- **Question**: What does a row of the collection show?
- **Decision**: As in Figma 4.1: the letter in the margin where a new letter starts, a category icon and the name. The icon is the recipe's first category in the app's fixed order. A recipe without a category has an empty place there, so the names stay in line. The chain that marks recipes with a link in Figma is left out.
- **Alternatives**: Showing every category's icon; adding a "has link" field to the contract.
- **Why**: The contract's list holds only the ID, the name and the categories, and `be-recipes` implements it unchanged. The chain can come later as an added field.
- **Depends on**: none

### D6: Order and letters

- **Question**: Who sorts the list, and what is a letter?
- **Decision**: The app shows the recipes in the order the repository gives and never sorts them itself. The letter follows the Hungarian alphabet: `Cs`, `Dz`, `Dzs`, `Gy`, `Ly`, `Ny`, `Sz`, `Ty` and `Zs` are letters of their own, and a long vowel belongs to its short pair (`Á` to `A`, `Ő` to `Ö`). A name that does not start with a letter goes under `#`.
- **Alternatives**: Only the first character, which puts "Csirkepaprikás" under C after "Cukkinis tészta".
- **Why**: It matches the backend's Hungarian order, so a letter does not come back twice.
- **Depends on**: none

### D7: Search

- **Question**: Does the list have a search, and what does it find?
- **Decision**: Yes, the Figma search field. It filters the loaded list in the app while the user types: recipes whose name contains the text, ignoring upper and lower case, accents, and spaces at the ends. "toltott" finds "Töltött paprika". The text stays when the user comes back from a recipe.
- **Alternatives**: Exact accents; searching on the backend, which has no such endpoint.
- **Why**: The list arrives whole, and many people type without accents on a phone.
- **Depends on**: none

### D8: When data is loaded

- **Question**: When does each screen fetch?
- **Decision**: The collection loads every time it is shown, also when the user comes back to it, and on pulling down. While it reloads, the earlier list stays visible. A recipe's details load once, when they are opened.
- **Alternatives**: Loading once and changing the list in the app after each delete; loading only on pulling down.
- **Why**: There is no offline cache, other members change the same recipes, and one rule covers returning after a delete now and after a save later.
- **Depends on**: none

### D9: Loading, empty and failed states

- **Question**: What do the screens show in these states, and with which text?
- **Decision**: The patterns of Figma 2.5, 2.6 and 4.2. Texts marked * are not in Figma for this screen:

| State | Text |
|---|---|
| Collection loads | *"Betöltjük a recepteket…" |
| Recipe loads | *"Betöltjük a receptet…" |
| No recipes | "Még nincsenek receptek", "Írd be a család kedvenceit, vagy ments el egy linket egy receptoldalról." |
| Search finds nothing | *"Nincs ilyen recept", without a picture |
| Collection failed | *"Most nem érjük el a recepteket", button "Újrapróbálás" |
| Recipe failed | *"Most nem érjük el a receptet", button "Újrapróbálás" |
| Reason: no connection or timeout | "Úgy tűnik, nincs internetkapcsolat. Ha újra van, próbáld meg még egyszer." |
| Reason: anything else | *"Valami hiba történt. Próbáld meg egy kicsit később." |
| Recipe no longer exists | *"Ez a recept már nincs meg", *"Lehet, hogy valaki közben törölte.", button *"Vissza a receptekhez" |
| Reload failed, list still shown | *"Nem sikerült frissíteni a recepteket." as a rust note above the list |

- **Alternatives**: One text for every failure, which would blame the connection for a server error.
- **Why**: Figma draws these states only for the planner.
- **Depends on**: D8

### D10: Links in the description

- **Question**: What is a link, how is it shown and where does it open?
- **Decision**:
  - A link is a word that starts with `http://`, `https://` or `www.`, or a domain name with a path, such as `streetkitchen.hu/rantott-hal`. Punctuation around it is not part of it. Without a scheme it opens with `https://`.
  - It opens in the phone's browser, as Figma 4.4 says.
  - Each different link gets a Figma Link Card below the description, in the order they appear. A line that holds only a link is left out of the text, because the card shows it. A link inside a sentence stays there and can be tapped too.
- **Alternatives**: An in-app browser, which needs a library or platform code; a bare domain such as `mindmegette.hu`, which would also catch a missing space after a full stop.
- **Why**: Figma 4.4 shows the link only on the card, but its example has the link on its own line.
- **Depends on**: none

### D11: Deleting

- **Question**: How does deleting work?
- **Decision**: "Recept törlése" at the bottom of the details opens the dialog of Figma 4.8. "Törlés" deletes and goes back to the collection; the button is disabled while the delete runs. If the recipe is already gone, that counts as deleted. On any other failure the recipe stays open with a rust note above the button: "Nem sikerült törölni a receptet. Próbáld újra." The dialog's sentence starts with "Az" before a vowel and "A" otherwise.
- **Alternatives**: Deleting by swiping in the list; an undo message, which Figma says there is none of.
- **Why**: It follows Figma. A note needs no decision about how long a toast stays, which belongs to `app-planner-ui`.
- **Depends on**: none

### D12: Tablets

- **Question**: What does a wide window show until the third change?
- **Decision**: The same screens as on a phone, at most 600 wide and centred beside the rail.
- **Alternatives**: Building the two columns now.
- **Why**: Two columns need their own rules for selection and back, and the phone matters first.
- **Depends on**: D1

### D13: Structure of the code

- **Question**: Where does the code live, and which pattern does it follow?
- **Decision**: A new package `.recipes`. MVI as in `kmp-presentation-mvi`, with one difference: the state holds the `DataError` and the screen picks the text, so there is no `UiText` class yet. ViewModels come from Koin through `koin-compose-viewmodel`, a new artifact of the Koin version already in use. The page frame (top bar, margin line, 600 limit) is a new design-system component, `AppPage`, because every feature screen needs it.
- **Alternatives**: Creating ViewModels by hand; keeping the frame inside `.recipes` until a second feature needs it.
- **Why**: Other screens will copy this first feature.
- **Depends on**: none

### D14: Repository interface

- **Question**: What does `RecipeRepository` offer in this change?
- **Decision**: Read the list, read one recipe, delete one recipe; each returns the app's `Result` with `DataError`. `app-recipes-form` adds create and update.
- **Alternatives**: Declaring all five now.
- **Why**: Nothing would call the other two yet.
- **Depends on**: D1

### D15: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Unit tests for both ViewModels and for the search, letter and link rules, with a fake repository that can wait and fail. `*UiTest`s for the two screens' states and for the way from the Profil tab to a recipe and back. By hand once per platform: a link opens the browser.
- **Alternatives**: Unit tests only.
- **Why**: `mobile/AGENTS.md` §6 expects both kinds.
- **Depends on**: none

### D16: "Újrapróbálás" is the dark button

- **Question**: Which button does the failed state use?
- **Decision**: The Primary button with the refresh icon, as Figma 2.6 draws it. `AppEmptyState` gets an `actionVariant` parameter, Honey by default. "Vissza a receptekhez" is Primary too.
- **Alternatives**: The Honey button that `AppEmptyState` had until now.
- **Why**: Figma wins. Found while reading 2.6 for task 2.3.
- **Depends on**: D9

### D17: Picture of the failed state

- **Question**: Which picture does a failure show when the connection is not the cause?
- **Decision**: The crossed-out signal (Illustration/Offline) for no connection and timeout, the pot for every other failure and for a recipe that no longer exists.
- **Alternatives**: The crossed-out signal for every failure, which blames the connection without words.
- **Why**: The spec blames the connection only when it is the cause. Figma draws only the offline case.
- **Depends on**: D9

### D18: Large system text

- **Question**: What gives way when the system text is at its largest?
- **Decision**: The search field grows when its placeholder wraps; until now it was fixed at 44. The letter in the margin shrinks to fit, like the navigation labels, because the margin does not grow.
- **Alternatives**: Cutting the placeholder off; letting "Dzs" run over the margin line.
- **Why**: `app-design-system`: text has no upper limit, and rows grow with it. The placeholder was cut off at the largest size on Android.
- **Depends on**: D5, D7

### D19: The end of the list above the keyboard

- **Question**: How does the user reach the last recipes while the keyboard is open?
- **Decision**: The list gets the keyboard's height as space at its end, so it can be scrolled further.
- **Alternatives**: Leaving the last rows behind the keyboard until it is closed.
- **Why**: Search results can be longer than the free part of the screen.
- **Depends on**: D7

## Facts

- The list item of the contract has the ID, the name and the categories, and nothing about links. Source: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/recipe/RecipeSummaryDto.kt`.
- No feature screen, repository or ViewModel exists in the app yet; the tabs are placeholders. Source: `mobile/shared/src/commonMain/kotlin/com/prekogdevs/csuporka/mobile/`.
- Screens: 4.1 `28:248`, 4.2 `28:514`, 4.3 `28:593`, 4.4 `28:741`, 4.8 `28:1290`; the loading pattern 2.5 `25:1053`, the failure pattern 2.6 `25:1125`; components Recipe Row `12:137`, Link Card `19:469`. Source: `docs/design/figma-build-state.json`.
- The texts and layouts above were read from `docs/design/design.html` and `docs/design/figma-recipes.js`, not from Figma itself. Where Figma differs, Figma wins (`mobile/AGENTS.md` §4).
- The sample names and their order are the 14 recipes of Figma 4.1. Source: `RECIPES` in `docs/design/figma-overlays.js`.
- `be-recipes` returns the list in Hungarian order and answers 404 when a deleted recipe is deleted again. Source: its plan, `openspec/changes/be-recipes/` in the main checkout, uncommitted on 2026-12-29.

## Out of scope

- Adding and editing recipes, the unit picker: `app-recipes-form` (D1).
- The recipe picker, two columns on a tablet: `app-recipes-picker` (D1).
- The real data source: `app-recipes-connect`.
- The profile screen and the recipe count on it: `app-household-ui`.
- Opening a recipe from the planner (Figma 2.7): `app-planner-ui`.

## Deferred

- Whether the delete dialog should also say that the recipe disappears from the plan and the shopping list (`specs/contract/domain-recipe`, "Deleting a recipe removes its uses"). Figma's text does not. To be settled in `app-recipes-connect`, when it becomes true.
