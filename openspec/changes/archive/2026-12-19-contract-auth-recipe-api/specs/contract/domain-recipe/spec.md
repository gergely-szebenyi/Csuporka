# Spec Delta

## ADDED Requirements

### Requirement: The recipe collection is ordered by name
The recipe collection SHALL be returned ordered by name in Hungarian alphabetical order, as the Unicode collation for Hungarian (CLDR locale `hu`) orders it. Recipes with the same name SHALL be ordered by created time, oldest first, and recipes with the same name and created time by UUID.

#### Scenario: Accented letter
- **WHEN** a household has the recipes `Bableves`, `Almás pite` and `Áfonyás muffin`
- **THEN** the collection lists `Áfonyás muffin`, `Almás pite`, `Bableves` in that order

#### Scenario: Double letter
- **WHEN** a household has the recipes `Csirkepaprikás` and `Cukkinis tészta`
- **THEN** the collection lists `Cukkinis tészta` before `Csirkepaprikás`, because `cs` comes after `c`

#### Scenario: Same name
- **WHEN** a household created a recipe named `Gulyásleves` on Monday and another named `Gulyásleves` on Tuesday
- **THEN** the collection lists Monday's recipe first
