# mobile/app-recipe-picker Specification

## Purpose

Defines how the user finds and chooses one of the household's recipes for a day, on a sheet that opens over the planner.

## Requirements

### Requirement: The picker offers every recipe for a day

The picker (Figma `26:248`) SHALL name the day it is opened for, ask "Mit főzzünk?" and list every recipe of the household, with the order and categories that `specs/mobile/app-recipe-collection/spec.md` gives. The day, the question and the search field SHALL stay visible while the list scrolls.

#### Scenario: Opened for a day
- **WHEN** the picker opens for "Szerda, december 9." in a household with 14 recipes
- **THEN** it shows that day, "Mit főzzünk?" and the 14 recipes

### Requirement: One tap chooses a recipe

A tap on a recipe SHALL choose it, with no further confirmation. Closing the picker in any other way SHALL choose nothing.

#### Scenario: Choosing
- **WHEN** the user taps "Rakott krumpli"
- **THEN** "Rakott krumpli" is the chosen recipe

#### Scenario: Closing
- **WHEN** the user closes the picker without tapping a recipe
- **THEN** no recipe is chosen

### Requirement: The picker can be searched

The search field, which is always visible, SHALL filter the picker's list by the rules of `specs/mobile/app-recipe-collection/spec.md`, requirement "The collection can be searched by name". It SHALL be empty each time the picker opens.

#### Scenario: Typing without accents
- **WHEN** the user types "toltott"
- **THEN** only "Töltött paprika" is listed

#### Scenario: Nothing found
- **WHEN** no recipe's name contains the typed text
- **THEN** the picker reads "Nincs ilyen recept" and keeps the text

#### Scenario: Opening again
- **GIVEN** the user typed "paprika" and closed the picker
- **WHEN** the picker opens again
- **THEN** the search field is empty and every recipe is listed

### Requirement: The picker loads the recipes whenever it opens

The picker SHALL load the recipes each time it opens, and show the texts of the collection's loading, failed and empty states. In a household without recipes it SHALL show no search field and no button.

#### Scenario: No connection
- **GIVEN** the phone has no connection and no list was loaded before
- **WHEN** the picker opens
- **THEN** it reads "Most nem érjük el a recepteket", and "Újrapróbálás" loads again

#### Scenario: No recipes
- **WHEN** the picker opens in a household without recipes
- **THEN** it reads "Még nincsenek receptek", without a search field

#### Scenario: Failed reload
- **GIVEN** the picker has an earlier list
- **WHEN** it opens again and loading fails
- **THEN** the earlier list stays, with "Nem sikerült frissíteni a recepteket."
