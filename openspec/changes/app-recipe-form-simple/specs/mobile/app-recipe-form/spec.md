# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
