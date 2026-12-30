# mobile/app-recipe-form Specification

## Purpose

Defines how the user adds a recipe to the household's collection and edits an existing one in the app: the form's fields, its checks, saving, and leaving without saving.

## Requirements

### Requirement: The form opens for a new and for an existing recipe

"Új recept" in the top bar of a collection with recipes, and "Első recept hozzáadása" on an empty one, SHALL open the empty form titled "Új recept". The pencil on a recipe's details SHALL open the form titled "Recept szerkesztése" with that recipe's saved content.

#### Scenario: New recipe
- **WHEN** the user taps "Új recept"
- **THEN** the form has an empty name and description, one empty ingredient line and no chosen category

#### Scenario: Existing recipe
- **WHEN** the user taps the pencil on a recipe with two ingredient lines and the category Hús
- **THEN** the form shows the recipe's name, description and two lines, and Hús is chosen

#### Scenario: Recipe deleted meanwhile
- **GIVEN** another member deleted the recipe
- **WHEN** the user taps the pencil
- **THEN** the form reads "Ez a recept már nincs meg" and has no "Mentés"

### Requirement: Only the name is required

The form SHALL save a recipe that has a name and nothing else. Without a name, "Mentés" SHALL save nothing and show "Add meg a recept nevét." under the field.

#### Scenario: Only a name
- **WHEN** the user types "Bableves" and taps "Mentés"
- **THEN** a recipe with that name, no description, no ingredient lines and no categories is saved

#### Scenario: Name of only spaces
- **WHEN** the name is three spaces and the user taps "Mentés"
- **THEN** nothing is saved, and the error is shown under the name

### Requirement: Errors appear on saving and then follow the typing

The form SHALL show no error before the first tap on "Mentés". After a tap that finds errors, it SHALL show them at their fields and bring the first one into view, and "Mentés" SHALL be disabled until all are fixed.

#### Scenario: Fixing the name
- **GIVEN** "Mentés" is disabled because the name is missing
- **WHEN** the user types a name
- **THEN** the error disappears and "Mentés" is enabled

#### Scenario: Error above the visible part
- **GIVEN** the name is empty and the form is scrolled to the categories
- **WHEN** the user taps "Mentés"
- **THEN** the name field is in view and has the cursor

#### Scenario: Error in the folded description
- **GIVEN** the description is folded and longer than its limit, and everything else is right
- **WHEN** the user taps "Mentés"
- **THEN** the description is unfolded and in view, with its error

### Requirement: An ingredient line is complete or empty

A line with some of its quantity, unit and name filled in SHALL be an error: the missing cells are marked and the line says "Töltsd ki mindhárom mezőt, vagy töröld a sort." A line with nothing filled in SHALL be left out without an error. The saved lines SHALL keep their order.

#### Scenario: Missing unit
- **GIVEN** a line with the quantity 1 and the name Só, without a unit
- **WHEN** the user taps "Mentés"
- **THEN** nothing is saved, the unit cell is marked, and the message is shown under that line

#### Scenario: Empty line between two lines
- **GIVEN** the lines Lencse, an empty one and Babérlevél
- **WHEN** the user saves
- **THEN** the recipe has the lines Lencse and Babérlevél, in this order

### Requirement: Ingredient lines can be added and removed

"Hozzávaló" SHALL add an empty line at the end and put the cursor in its quantity. The X of a line SHALL remove that line. With 50 lines "Hozzávaló" SHALL be disabled.

#### Scenario: Removing the middle line
- **GIVEN** the lines Lencse, Vöröshagyma and Babérlevél
- **WHEN** the user taps the X of Vöröshagyma
- **THEN** Lencse and Babérlevél stay, with their quantities and units

#### Scenario: Fifty lines
- **WHEN** the form has 50 ingredient lines
- **THEN** "Hozzávaló" cannot be tapped until a line is removed

### Requirement: The unit is chosen from the fixed list

Tapping a line's unit SHALL open a sheet titled "Egység" with the 11 units of `specs/contract/domain-recipe/spec.md`, "Ingredient lines", in that order. Choosing one SHALL close the sheet and show the unit in the line. The unit SHALL NOT be typed.

#### Scenario: Choosing a unit
- **WHEN** the user taps the unit cell and then "dkg"
- **THEN** the sheet closes and the line's unit is dkg

#### Scenario: Closing without a choice
- **GIVEN** a line with the unit g
- **WHEN** the user opens the sheet and closes it without choosing
- **THEN** the unit is still g

### Requirement: Categories are chosen by tapping

A tap on "Kategóriák" SHALL open a sheet with all six categories; there a tap SHALL choose one and another tap SHALL clear it, and the sheet SHALL stay open until the user closes it. Screen readers SHALL announce each as a checkbox with its state. The row "Kategóriák" SHALL name the chosen ones.

#### Scenario: Choosing two and clearing one
- **WHEN** the user taps Hús, Hal and then Hús again
- **THEN** only Hal is chosen

#### Scenario: Back in the form
- **GIVEN** the user chose Hús and then Főzelék on the sheet
- **WHEN** the user closes the sheet
- **THEN** the row reads "Főzelék, Hús"

#### Scenario: Nothing chosen
- **WHEN** the recipe has no category
- **THEN** the row reads only "Kategóriák"

### Requirement: Too long texts are errors

A text above its limit in `specs/contract/domain-recipe/spec.md` SHALL stay as typed and be an error that names the limit.

#### Scenario: Name of 101 characters
- **WHEN** the user saves a name of 101 characters
- **THEN** nothing is saved, and "Legfeljebb 100 karakter lehet." is shown under the name

#### Scenario: Quantity of 21 characters
- **WHEN** the user saves a complete line whose quantity has 21 characters
- **THEN** the line says "A mennyiség legfeljebb 20 karakter lehet."

### Requirement: Spaces around the texts are not saved

The form SHALL remove whitespace from both ends of the name, the description, the quantities and the ingredient names before it checks and saves them.

#### Scenario: Space after the name
- **WHEN** the user saves the name "Bableves " with a space at its end
- **THEN** the saved name is "Bableves"

### Requirement: Saving returns to the screen before

After a successful save the form SHALL close. The screen under it SHALL show the saved content: the collection lists a new recipe, and the details show an edited one. While saving runs, "Mentés" SHALL be disabled.

#### Scenario: New recipe in the collection
- **GIVEN** a collection of 14 recipes
- **WHEN** the user saves the new recipe "Almás pite"
- **THEN** the collection is shown with 15 recipes, and "Almás pite" stands before "Bableves"

#### Scenario: Edited recipe
- **WHEN** the user changes a recipe's name to "Lencsefőzelék" and saves
- **THEN** its details are shown with the name "Lencsefőzelék"

#### Scenario: Double tap
- **WHEN** the user taps "Mentés" twice quickly
- **THEN** one recipe is saved

### Requirement: A failed save keeps the form

If saving fails, the form SHALL stay open with everything typed and say "Nem sikerült menteni a receptet. Próbáld újra." If the edited recipe no longer exists, it SHALL say "Ezt a receptet közben valaki törölte, ezért nem tudjuk menteni."

#### Scenario: No connection
- **GIVEN** the phone has no connection
- **WHEN** the user taps "Mentés" on a valid form
- **THEN** the form stays with its content and the message, and "Mentés" can be tapped again

### Requirement: Leaving a changed form needs a confirmation

The X, back on Android and the back swipe on iOS SHALL close an unchanged form at once. When something has changed, they SHALL ask "Elveted a változtatásokat?" first, and only "Elvetem" SHALL close the form without saving.

#### Scenario: Unchanged form
- **WHEN** the user opens the form and taps the X
- **THEN** the form closes without a question

#### Scenario: Changed back by hand
- **GIVEN** the user added a letter to the name and deleted it again
- **WHEN** the user taps the X
- **THEN** the form closes without a question

#### Scenario: Continuing
- **GIVEN** the user typed a name and tapped the X
- **WHEN** the user taps "Folytatom"
- **THEN** the form is still open with the name

### Requirement: Typed content survives rotation

Rotating the phone or switching between light and dark SHALL keep everything typed and chosen in the form.

#### Scenario: Rotation
- **GIVEN** a form with a name, a line and a category
- **WHEN** the phone is rotated
- **THEN** all three are still there

### Requirement: The description is folded until it is needed

The form SHALL open with the description folded into the row "Leírás", which shows the beginning of the text on one line (Figma `110:5281`). A tap SHALL turn the row into the text field with the cursor in it (Figma `28:1008`), and it SHALL stay unfolded until the form closes.

#### Scenario: Unfolding
- **GIVEN** a recipe with a description
- **WHEN** the user taps "Leírás"
- **THEN** the field shows the whole description and has the cursor

#### Scenario: Empty description
- **WHEN** the form of a new recipe opens
- **THEN** the row reads only "Leírás"

#### Scenario: Rotation
- **GIVEN** the user unfolded the description and typed into it
- **WHEN** the phone is rotated
- **THEN** the field is still unfolded with the typed text

### Requirement: Deleting a recipe needs a confirmation

While an existing recipe is edited, "Recept törlése" in the top bar SHALL open a dialog that names the recipe as it was saved (Figma `28:1290`). Only its "Törlés" button SHALL delete the recipe. The app SHALL then return to the screen from which the recipe was opened. The form of a new recipe SHALL have no "Recept törlése".

#### Scenario: Confirmed
- **GIVEN** "Lencsefőzelék fasírttal" was opened from the collection, and its form shows the delete dialog
- **WHEN** the user taps "Törlés"
- **THEN** the collection is shown without "Lencsefőzelék fasírttal"

#### Scenario: Opened from the planner
- **GIVEN** a recipe was opened from a planned day
- **WHEN** the user deletes it in its form
- **THEN** the planner is shown

#### Scenario: Cancelled
- **GIVEN** the delete dialog is open and the form has unsaved changes
- **WHEN** the user taps "Mégse"
- **THEN** the dialog closes, the form keeps the changes, and the recipe is not deleted

#### Scenario: Name starting with a vowel
- **WHEN** the delete dialog opens for "Almás pite"
- **THEN** its text starts with "Az Almás pite"

#### Scenario: New recipe
- **WHEN** the user opens the form with "Új recept"
- **THEN** the top bar offers closing and "Mentés" only

### Requirement: A failed delete keeps the form

If deleting fails, the form SHALL stay open with everything typed and say "Nem sikerült törölni a receptet. Próbáld újra." A recipe that no longer exists SHALL count as deleted. While the delete or a save runs, "Recept törlése" and "Mentés" SHALL both be disabled.

#### Scenario: No connection
- **GIVEN** the phone has no connection
- **WHEN** the user confirms the delete
- **THEN** the form stays with its content and the message, and "Recept törlése" can be used again

#### Scenario: Already deleted by another member
- **GIVEN** another member deleted the recipe while the user was editing it
- **WHEN** the user confirms the delete
- **THEN** the form closes without an error
