# mobile/app-recipe-collection Specification

## Purpose

Defines how the user reaches, browses and searches the household's recipes in the app, and how they read a recipe, open its links and delete it.

## Requirements

### Requirement: The recipe collection opens from the Profil tab

The row "Receptek" on the Profil tab SHALL open the recipe collection inside that tab. The top bar's back button, and back on Android, SHALL lead from a recipe to the collection and from the collection to the Profil tab's first screen.

#### Scenario: Opening the collection
- **GIVEN** the Profil tab shows its first screen
- **WHEN** the user taps "Receptek"
- **THEN** the recipe collection is shown and Profil is still the selected tab

#### Scenario: Back from a recipe
- **GIVEN** the user opened a recipe from the collection
- **WHEN** the user goes back twice
- **THEN** the collection is shown first, and then the Profil tab's first screen

### Requirement: The collection lists every recipe of the household

The collection (Figma `28:248`) SHALL list every recipe of the household by name, in the order in which it receives them. The app SHALL NOT sort them itself.

#### Scenario: Fourteen recipes
- **GIVEN** the household has 14 recipes
- **WHEN** the collection is shown
- **THEN** it lists the 14 names in the order received

#### Scenario: Two recipes with the same name
- **GIVEN** the household has two recipes named "Gulyásleves"
- **WHEN** the collection is shown
- **THEN** both are listed, and each opens its own recipe

### Requirement: The collection can be searched by name

"Keresés" in the top bar SHALL open a search field there with the cursor in it. While the user types, the collection SHALL list only the recipes whose name contains the typed text, ignoring upper and lower case, accents, and spaces at either end. The field and its text SHALL stay when the user comes back from a recipe. "Keresés bezárása" SHALL close the field, clear the text and show every recipe again.

#### Scenario: Typing without accents
- **GIVEN** the collection has "Töltött paprika" and "Paprikás csirke nokedlivel", and the search is open
- **WHEN** the user types "toltott"
- **THEN** only "Töltött paprika" is listed

#### Scenario: Nothing found
- **WHEN** the user types a text that no recipe's name contains
- **THEN** the screen reads "Nincs ilyen recept" and the search field keeps the text

#### Scenario: Coming back from a recipe
- **GIVEN** the user typed "paprika" and opened a recipe
- **WHEN** the user goes back
- **THEN** the search field still reads "paprika" and the list is still filtered

#### Scenario: Closing the search
- **GIVEN** the user typed "paprika"
- **WHEN** the user taps "Keresés bezárása"
- **THEN** every recipe is listed, and the top bar offers "Keresés" and "Új recept" again

#### Scenario: Scrolled list
- **WHEN** the user opens the search and scrolls the list
- **THEN** the search field stays visible

### Requirement: The collection reloads whenever it is shown

The collection SHALL load its recipes every time it is shown and when the user pulls it down. While it reloads, the earlier list SHALL stay visible. If a reload fails, the earlier list SHALL stay and the screen SHALL say "Nem sikerült frissíteni a recepteket." until a reload succeeds.

#### Scenario: Another member added a recipe
- **GIVEN** the user is on a recipe's details, and another member adds a recipe
- **WHEN** the user goes back to the collection
- **THEN** the new recipe appears in the list without pulling down

#### Scenario: Reload without a connection
- **GIVEN** the collection shows 14 recipes and the phone has lost its connection
- **WHEN** the user pulls the list down
- **THEN** the 14 recipes stay, and the screen says "Nem sikerült frissíteni a recepteket."

### Requirement: The collection shows its loading, empty and failed states

With no list to show yet, the collection SHALL show the loading state "Betöltjük a recepteket…" while it loads, the empty state (Figma `28:514`) when the household has no recipes, and "Most nem érjük el a recepteket" with the button "Újrapróbálás" when loading failed. The failed state SHALL blame the connection only when there was no connection or the request timed out.

#### Scenario: No recipes
- **WHEN** the household has no recipes
- **THEN** the screen reads "Még nincsenek receptek" and offers neither "Keresés" nor "Új recept" in the top bar

#### Scenario: No connection
- **GIVEN** the phone has no connection
- **WHEN** the user opens the collection
- **THEN** the failed state says that there seems to be no internet connection

#### Scenario: Server error
- **WHEN** loading fails because of an error in the backend
- **THEN** the failed state says that something went wrong, and does not mention the connection

#### Scenario: Trying again
- **GIVEN** the failed state is shown and the connection is back
- **WHEN** the user taps "Újrapróbálás"
- **THEN** the loading state is shown and then the list

### Requirement: A recipe's details show everything saved in it

Tapping a recipe SHALL open its details (Figma `28:593`): its name, categories, ingredient lines in their saved order, each with its quantity and unit, and its description. The description SHALL keep its line breaks. A part that the recipe does not have SHALL be left out. Screen readers SHALL read an ingredient line as one element.

#### Scenario: Full recipe
- **WHEN** the user opens a recipe with two categories, a description and the ingredient line Lencse, 500, g
- **THEN** the details show the name, both categories, the line "500 g" "Lencse" and then the description

#### Scenario: Recipe with only a name
- **WHEN** the user opens a recipe that has only a name
- **THEN** the details show the name and nothing else

#### Scenario: Long quantity
- **GIVEN** an ingredient line whose quantity has 20 characters
- **WHEN** the details are shown with the largest text size
- **THEN** the quantity and the name can both be read in full

#### Scenario: Nothing to delete here
- **WHEN** a recipe's details are shown
- **THEN** they offer editing the recipe and no way to delete it

### Requirement: Links in the description open in the browser

The details SHALL show every link of the description where it stands in the text, marked as a link (Figma `28:741`). A tap on it SHALL open it in the phone's browser.

#### Scenario: Link on its own line
- **GIVEN** a description with the line "Anya receptje" and then the line "streetkitchen.hu/rantott-hal"
- **WHEN** the details are shown
- **THEN** both lines are in the text, and the second is a link

#### Scenario: Link inside a sentence
- **GIVEN** the description "Innen: https://example.com/lecso"
- **WHEN** the user taps the link in the text
- **THEN** the browser opens `https://example.com/lecso`

#### Scenario: The same link twice
- **WHEN** a description holds the same link twice
- **THEN** both places open it

### Requirement: The app recognizes web links only

A word of the description SHALL count as a link when it starts with `http://`, `https://` or `www.`, or is a domain name followed by a path. Punctuation around it SHALL NOT belong to it. A link without a scheme SHALL open with `https://`. No other scheme SHALL be opened.

#### Scenario: Link without a scheme
- **WHEN** the user opens the link "streetkitchen.hu/rantott-hal"
- **THEN** the browser opens `https://streetkitchen.hu/rantott-hal`

#### Scenario: Full stop after a link
- **WHEN** a description reads "Innen: https://example.com/lecso."
- **THEN** the link is `https://example.com/lecso`

#### Scenario: Missing space after a sentence
- **WHEN** a description reads "Főzd puhára.Majd szűrd le."
- **THEN** it has no link

#### Scenario: Another scheme
- **WHEN** a description holds "javascript:alert(1)" or "tel:123"
- **THEN** it has no link

### Requirement: The details show their loading and failed states

The details SHALL show "Betöltjük a receptet…" while the recipe loads, and "Most nem érjük el a receptet" with the button "Újrapróbálás" when loading failed. When the recipe no longer exists, they SHALL say "Ez a recept már nincs meg" and offer the way back to the collection instead of trying again.

#### Scenario: Recipe deleted by another member
- **GIVEN** the collection still lists a recipe that another member has deleted
- **WHEN** the user opens it
- **THEN** the screen reads "Ez a recept már nincs meg", and "Vissza a receptekhez" leads to the collection, which no longer lists it

#### Scenario: Failed loading
- **GIVEN** loading a recipe failed because the request timed out
- **WHEN** the user taps "Újrapróbálás" and the connection works again
- **THEN** the recipe's details are shown

### Requirement: Recipe screens stay readable in a wide window

In a window 600dp wide or wider, the collection and the details SHALL be at most 600dp wide and centred beside the navigation rail.

#### Scenario: Tablet in portrait
- **GIVEN** a window 820dp wide
- **WHEN** the collection is shown
- **THEN** its content is 600dp wide, with equal space on both sides between the rail and the window's edge

### Requirement: Sample recipes stand in for the backend

Until the app reads recipes from the backend, it SHALL show a fixed set of 14 sample recipes, among them one with a link and no ingredient lines. Deleting one SHALL last until the app is closed.

#### Scenario: Restart after a delete
- **GIVEN** the user deleted a sample recipe
- **WHEN** the app is closed and started again
- **THEN** the collection lists all 14 sample recipes

### Requirement: A row shows every category of its recipe

Below its name each row SHALL show every category of the recipe with icon and name, in the order that `specs/mobile/app-recipes/spec.md`, requirement "Categories appear in a fixed order", gives. A recipe without a category SHALL show only its name. Screen readers SHALL announce the row as one button with the name and the categories.

#### Scenario: Several categories
- **WHEN** a recipe has the categories Krumpli and Hal
- **THEN** its row shows Hal and then Krumpli

#### Scenario: No category
- **WHEN** a recipe has no category
- **THEN** its row shows only its name

#### Scenario: Six categories with large text
- **WHEN** a recipe has all six categories and the text size is the largest
- **THEN** the categories continue on further lines, and each can be read in full
