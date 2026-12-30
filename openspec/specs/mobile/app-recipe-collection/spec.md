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

The collection (Figma `28:248`) SHALL show how many recipes the household has and list all of them by name, in the order in which it receives them. The app SHALL NOT sort them itself.

#### Scenario: Fourteen recipes
- **GIVEN** the household has 14 recipes
- **WHEN** the collection is shown
- **THEN** it reads "14 recept a háztartásban" and lists the 14 names in the order received

#### Scenario: Two recipes with the same name
- **GIVEN** the household has two recipes named "Gulyásleves"
- **WHEN** the collection is shown
- **THEN** both are listed, and each opens its own recipe

### Requirement: Recipes stand under their Hungarian letter

The first recipe of each letter SHALL show that letter in the margin. `Cs`, `Dz`, `Dzs`, `Gy`, `Ly`, `Ny`, `Sz`, `Ty` and `Zs` SHALL count as letters of their own, and a long vowel SHALL count as its short pair. A name that does not start with a letter SHALL stand under `#`.

#### Scenario: Long and short vowel
- **WHEN** the collection lists "Áfonyás muffin" and then "Almás pite"
- **THEN** "Áfonyás muffin" shows the letter A and "Almás pite" shows none

#### Scenario: Double letter
- **WHEN** the collection lists "Cukkinis tészta" and then "Csirkepaprikás"
- **THEN** the first shows the letter C and the second the letter Cs

#### Scenario: Name starting with a digit
- **WHEN** the collection lists "3 perces tészta"
- **THEN** it shows `#`

### Requirement: A row shows the recipe's first category

Each row SHALL show the icon of the recipe's first category, in the order that `specs/mobile/app-recipes/spec.md`, requirement "Categories appear in a fixed order", gives. A recipe without a category SHALL show no icon. Screen readers SHALL announce the row as one button with the recipe's name.

#### Scenario: Several categories
- **WHEN** a recipe has the categories Krumpli and Hal
- **THEN** its row shows the icon of Hal

#### Scenario: No category
- **WHEN** a recipe has no category
- **THEN** its row shows only its name, in line with the other names

### Requirement: The collection can be searched by name

While the user types into the search field, the collection SHALL list only the recipes whose name contains the typed text, ignoring upper and lower case, accents, and spaces at either end. The text SHALL stay when the user comes back from a recipe.

#### Scenario: Typing without accents
- **GIVEN** the collection has "Töltött paprika" and "Paprikás csirke nokedlivel"
- **WHEN** the user types "toltott"
- **THEN** only "Töltött paprika" is listed

#### Scenario: Nothing found
- **WHEN** the user types a text that no recipe's name contains
- **THEN** the screen reads "Nincs ilyen recept" and the search field keeps the text

#### Scenario: Coming back from a recipe
- **GIVEN** the user typed "paprika" and opened a recipe
- **WHEN** the user goes back
- **THEN** the search field still reads "paprika" and the list is still filtered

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
- **THEN** the screen reads "Még nincsenek receptek" and shows no search field and no count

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

Tapping a recipe SHALL open its details (Figma `28:593`): its name, categories, description, and ingredient lines in their saved order, each with its quantity and unit. The description SHALL keep its line breaks. A part that the recipe does not have SHALL be left out, together with its heading.

#### Scenario: Full recipe
- **WHEN** the user opens a recipe with two categories, a description and the ingredient line Lencse, 500, g
- **THEN** the details show the name, both categories, the description, the heading "Hozzávalók" and the line "Lencse" with "500 g"

#### Scenario: Recipe with only a name
- **WHEN** the user opens a recipe that has only a name
- **THEN** the details show the name and "Recept törlése", and no "Hozzávalók" heading

### Requirement: Links in the description open in the browser

The details SHALL show each different link of the description on a card (Figma `28:741`) with the button "Megnyitás böngészőben", which opens the link in the phone's browser. A line that holds only a link SHALL appear only as its card. A link inside a sentence SHALL also stay in the text and open when tapped.

#### Scenario: Link on its own line
- **GIVEN** a description with the line "Anya receptje" and then the line "streetkitchen.hu/rantott-hal"
- **WHEN** the details are shown
- **THEN** the text reads "Anya receptje", and one card shows "streetkitchen.hu/rantott-hal"

#### Scenario: Link inside a sentence
- **GIVEN** the description "Innen: https://example.com/lecso"
- **WHEN** the user taps the link in the text or the button on its card
- **THEN** the browser opens `https://example.com/lecso`

#### Scenario: The same link twice
- **WHEN** a description holds the same link twice
- **THEN** the details show one card for it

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

### Requirement: A recipe with only a link says what the shopping list shows

When a recipe has a link and no ingredient lines, its details SHALL say "Ehhez a recepthez nincs hozzávalólista, a bevásárlólistán a link jelenik meg."

#### Scenario: Link and no ingredients
- **WHEN** the user opens a recipe with a link and no ingredient lines
- **THEN** the details show the note

#### Scenario: Link and ingredients
- **WHEN** the user opens a recipe with a link and one ingredient line
- **THEN** the details show the ingredient line and no note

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

### Requirement: Deleting a recipe needs a confirmation

"Recept törlése" SHALL open a dialog that names the recipe (Figma `28:1290`). Only its "Törlés" button SHALL delete the recipe; the app SHALL then return to the collection, which no longer lists it. While the delete runs, "Recept törlése" SHALL be disabled.

#### Scenario: Confirmed
- **GIVEN** the delete dialog of "Lencsefőzelék fasírttal" is open
- **WHEN** the user taps "Törlés"
- **THEN** the collection is shown without "Lencsefőzelék fasírttal", and its count is one lower

#### Scenario: Cancelled
- **GIVEN** the delete dialog is open
- **WHEN** the user taps "Mégse"
- **THEN** the dialog closes, and the recipe stays open and is not deleted

#### Scenario: Name starting with a vowel
- **WHEN** the delete dialog opens for "Almás pite"
- **THEN** its text starts with "Az Almás pite"

### Requirement: A failed delete keeps the recipe open

If deleting fails, the details SHALL stay open and say "Nem sikerült törölni a receptet. Próbáld újra." A recipe that no longer exists SHALL count as deleted.

#### Scenario: No connection
- **GIVEN** the phone has no connection
- **WHEN** the user confirms the delete
- **THEN** the recipe stays open with the message, and "Recept törlése" can be used again

#### Scenario: Already deleted by another member
- **GIVEN** another member deleted the recipe while the user was reading it
- **WHEN** the user confirms the delete
- **THEN** the collection is shown, without an error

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
