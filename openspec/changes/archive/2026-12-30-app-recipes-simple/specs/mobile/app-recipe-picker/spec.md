# Spec Delta

## MODIFIED Requirements

### Requirement: The picker offers every recipe for a day

The picker (Figma `26:248`) SHALL name the day it is opened for, ask "Mit főzzünk?" and list every recipe of the household, with the order and categories that `specs/mobile/app-recipe-collection/spec.md` gives. The day, the question and the search field SHALL stay visible while the list scrolls.

#### Scenario: Opened for a day
- **WHEN** the picker opens for "Szerda, december 9." in a household with 14 recipes
- **THEN** it shows that day, "Mit főzzünk?" and the 14 recipes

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
