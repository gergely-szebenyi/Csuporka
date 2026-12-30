# Spec Delta

## MODIFIED Requirements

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
