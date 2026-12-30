# Spec Delta

## RENAMED Requirements

- FROM: `### Requirement: Checked manual items can be removed`
- TO: `### Requirement: Checked manual items are removed together`

## REMOVED Requirements

### Requirement: The list holds the ingredients of the coming seven days

**Reason**: The groups by recipe with their days are replaced by one merged list.
**Migration**: See "The same ingredient is one row" and "The recipes stand folded below the list".

### Requirement: A recipe without ingredients shows its description

**Reason**: It is part of the folded recipes now.
**Migration**: See "The recipes stand folded below the list".

## ADDED Requirements

### Requirement: The same ingredient is one row

The Bevásárlás tab SHALL show the ingredients of the recipes on the loaded list in one list (Figma `27:248`). Unchecked ingredients whose names differ only in case or surrounding spaces SHALL be one row with their quantities joined by " + ". Ingredients SHALL stand in the order of the Hungarian alphabet, and manual items after them, each in its own row.

#### Scenario: Two recipes need sour cream
- **GIVEN** two planned recipes need 400 g "Tejföl" each
- **WHEN** the list is shown
- **THEN** "Tejföl" stands on it once with "400 g + 400 g"

#### Scenario: Manual item with an ingredient's name
- **GIVEN** a recipe needs "Tejföl", and "Tejföl" was also added by hand
- **WHEN** the list is shown
- **THEN** there are two rows, and the one added by hand stands after the ingredients

### Requirement: Checked items stand under "Kipipálva"

Checked items SHALL stand below the list in the part "Kipipálva" with the number of its rows. It SHALL be folded until the user opens it, but open when nothing is left to buy and the user has not folded it. Without checked items it SHALL NOT be shown.

#### Scenario: Buying something
- **WHEN** the user taps "Burgonya" on the list
- **THEN** it leaves the list, and the number beside "Kipipálva" grows by one

#### Scenario: One of two parts is bought
- **GIVEN** the "Tejföl" of one recipe is checked and that of another is not
- **WHEN** the user opens "Kipipálva"
- **THEN** the list has "Tejföl" with the missing quantity, and "Kipipálva" has it with the quantity that is bought

#### Scenario: Everything is bought
- **WHEN** the last item is checked
- **THEN** "Kipipálva" is open and shows every item (Figma `27:444`)

### Requirement: The recipes stand folded below the list

Under "Receptek szerint" every recipe of the list SHALL stand once, folded, with how many of its ingredients are checked. An open recipe SHALL show its ingredients, which can be checked one by one. A recipe without ingredients SHALL show "link" when its description has one; open, it SHALL show "Nincs hozzávalólista." with the description, if any, and SHALL open the links in the browser.

#### Scenario: Partly bought
- **GIVEN** two of the five ingredients of "Lencsefőzelék fasírttal" are checked
- **WHEN** the list is shown
- **THEN** the recipe says "2/5 megvan"

#### Scenario: Recipe with a link
- **GIVEN** a planned recipe has no ingredients, and "streetkitchen.hu/hal" is in its description
- **WHEN** the user opens the recipe and taps the link
- **THEN** the browser opens the address

## MODIFIED Requirements

### Requirement: A check mark is shown at once

A tap on a row SHALL check or uncheck all its items at once and save them. An item that cannot be saved SHALL return to its earlier state, and the app SHALL say once "Nem sikerült menteni a pipát. Próbáld újra." A list loaded meanwhile SHALL NOT overwrite a mark that is still being saved.

#### Scenario: No connection
- **WHEN** the user checks an item and saving fails
- **THEN** the item is unchecked again and the message is shown

#### Scenario: Two quick taps
- **WHEN** the user checks an item and unchecks it before the first is saved
- **THEN** both are saved in that order, and the item stays unchecked

#### Scenario: Ingredient of two recipes
- **GIVEN** "Tejföl" is one row for two recipes
- **WHEN** the user taps it
- **THEN** it is checked under both recipes

### Requirement: Manual items are added on a sheet

"Új tétel" SHALL open a sheet with a text field. An item of 1-100 characters, without the spaces around it, SHALL be added to the end of the list. When adding fails, the sheet SHALL stay open with the text and the reason.

#### Scenario: Adding an item
- **WHEN** the user types "2 csomag WC-papír" and taps "Hozzáadás"
- **THEN** the sheet closes and the item is on the list, unchecked

#### Scenario: Empty or too long
- **WHEN** the field holds only spaces, or more than 100 characters
- **THEN** "Hozzáadás" is disabled

#### Scenario: List is full
- **WHEN** the list already holds 100 manual items and the user adds another
- **THEN** the sheet says that at most 100 fit

### Requirement: Checked manual items are removed together

While a manual item is checked, the open "Kipipálva" SHALL offer "Kipipált saját tételek törlése", which SHALL delete the checked manual items and no other item.

#### Scenario: One of two is checked
- **GIVEN** "Tej" and "WC-papír" were added by hand, and only "Tej" is checked
- **WHEN** the user taps "Kipipált saját tételek törlése"
- **THEN** "Tej" is gone, and "WC-papír" and the checked ingredients stay

### Requirement: A wide shopping list has two columns

When the page is at least 560dp wide at the text scale, the merged list with "Kipipálva" SHALL be the first column and "Receptek szerint" the second (Figma `59:2017`). They SHALL scroll together.

#### Scenario: Tablet
- **WHEN** the shopping list tab is shown in a window 820dp wide
- **THEN** "Receptek szerint" stands beside the merged list

#### Scenario: Phone
- **WHEN** the shopping list is shown in a window 393dp wide
- **THEN** "Receptek szerint" stands below the merged list
