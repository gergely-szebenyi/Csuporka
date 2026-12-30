# mobile/app-shopping-list Specification

## Purpose

Defines what the app's shopping list shows, how its items are checked, how manual items are added and removed, and how the list is loaded.

## Requirements

### Requirement: The list holds the ingredients of the coming seven days

The Bevásárlás tab SHALL show the recipes planned for the days of the loaded list, by their first day, each once, with its days and its ingredients. The days SHALL come from the list, not from the device's clock.

#### Scenario: Recipe on two neighbouring days
- **GIVEN** a recipe is planned for Sunday and Monday
- **WHEN** the list is shown
- **THEN** the recipe stands on it once, with "V–H" beside its name

#### Scenario: The days covered
- **WHEN** the list lasts from December 5 to December 11
- **THEN** the title's date is "dec. 5–11., a tervből"

### Requirement: A recipe without ingredients shows its description

A recipe without ingredients SHALL show "Nincs hozzávalólista." with its description, if any, and SHALL offer to open the description's links in the browser.

#### Scenario: Description with a link
- **GIVEN** a planned recipe has no ingredients, and "streetkitchen.hu/hal" is in its description
- **WHEN** the user taps the link
- **THEN** the browser opens the address

### Requirement: A check mark is shown at once

A tap on an item SHALL check or uncheck it at once and save it. When saving fails, the item SHALL return to its earlier state and the app SHALL say "Nem sikerült menteni a pipát. Próbáld újra." A list loaded meanwhile SHALL NOT overwrite a mark that is still being saved.

#### Scenario: No connection
- **WHEN** the user checks an item and saving fails
- **THEN** the item is unchecked again and the message is shown

#### Scenario: Two quick taps
- **WHEN** the user checks an item and unchecks it before the first is saved
- **THEN** both are saved in that order, and the item stays unchecked

### Requirement: Manual items are added on a sheet

"Új tétel" SHALL open a sheet with a text field. An item of 1-100 characters, without the spaces around it, SHALL be added to the group "Saját tételek", above the recipes. When adding fails, the sheet SHALL stay open with the text and the reason.

#### Scenario: Adding an item
- **WHEN** the user types "2 csomag WC-papír" and taps "Hozzáadás"
- **THEN** the sheet closes and the item is on the list, unchecked

#### Scenario: Empty or too long
- **WHEN** the field holds only spaces, or more than 100 characters
- **THEN** "Hozzáadás" is disabled

#### Scenario: List is full
- **WHEN** the list already holds 100 manual items and the user adds another
- **THEN** the sheet says that at most 100 fit

### Requirement: Checked manual items can be removed

While a manual item is checked, the group SHALL offer "Kipipáltak törlése", which SHALL delete the checked manual items and no other item.

#### Scenario: One of two is checked
- **GIVEN** "Tej" is checked and "WC-papír" is not
- **WHEN** the user taps "Kipipáltak törlése"
- **THEN** only "WC-papír" stays in the group

### Requirement: An empty list leads to the planner

Without planned recipes and manual items the list SHALL say "Üres a kosár" and offer "Tervező megnyitása", which SHALL select the Tervező tab.

#### Scenario: Nothing planned
- **GIVEN** the list is empty
- **WHEN** the user taps "Tervező megnyitása"
- **THEN** the planner is shown and Tervező is selected

### Requirement: The list is loaded each time it appears

The list SHALL be loaded each time the tab appears and when it is pulled down, with the earlier list staying visible. A failed first load SHALL offer "Újrapróbálás". A failed reload SHALL keep the earlier list with a message.

#### Scenario: Recipe deleted meanwhile
- **GIVEN** a planned recipe was deleted since the list was shown
- **WHEN** the user returns to the Bevásárlás tab
- **THEN** its items are gone, and the other items keep their check marks

#### Scenario: Failed refresh
- **WHEN** the user pulls the list down and the load fails
- **THEN** the items stay, with a message above them

### Requirement: A wide shopping list has two columns

When the page is at least 560dp wide at the text scale, the shopping list SHALL show its groups in two columns that scroll together. The order SHALL go down the first column and then down the second, and a group SHALL NOT be split.

#### Scenario: Tablet
- **GIVEN** four planned recipes with five, one, four and four rows
- **WHEN** the shopping list tab is shown in a window 820dp wide
- **THEN** the first two are in the first column and the last two in the second

#### Scenario: Phone
- **WHEN** the shopping list is shown in a window 393dp wide
- **THEN** all groups are in one column

### Requirement: The list beside the planner only shows and marks

Beside the planner the shopping list SHALL have its title but neither the wordmark nor the button for a new item. Marking items SHALL work as on the tab.

#### Scenario: Mark beside the planner
- **WHEN** the user marks "Tejföl" beside the planner and opens the tab Bevásárlás
- **THEN** "Tejföl" is marked there too
