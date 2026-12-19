# domain-recipe Specification

## Purpose

Defines what a recipe is in a household's collection: its fields and limits, how links are kept, the fixed categories and units, ingredient lines, and what deleting a recipe removes.

## Requirements

### Requirement: Recipe fields
Every recipe SHALL have a UUID assigned by the backend, a required name of 1–100 characters, an optional description of up to 5000 characters, 0–50 ingredient lines and 0–6 distinct categories. The backend SHALL set its created and updated times in UTC; the updated time SHALL change whenever the recipe changes.

#### Scenario: Recipe with only a name
- **WHEN** a recipe is saved with the name `Bableves`, the description `""`, no ingredient lines and no categories
- **THEN** it is stored, and a later read returns the description `""`, no ingredient lines and no categories

#### Scenario: Missing name
- **WHEN** a recipe is saved without its name field
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Empty name
- **WHEN** a recipe is saved with the name `""`
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and a `REQUIRED` field error for the name, and nothing is stored

#### Scenario: Too many ingredient lines
- **WHEN** a recipe is saved with 51 ingredient lines
- **THEN** the request is rejected with a validation error for the ingredients and nothing is stored

#### Scenario: Description over the limit
- **WHEN** a recipe is saved with a description of 5001 characters
- **THEN** the request is rejected with a validation error for the description and nothing is stored

### Requirement: Recipe names need not be unique
Two recipes in the same household SHALL be allowed to have the same name. Each SHALL remain a separate recipe with its own UUID.

#### Scenario: Two recipes with the same name
- **WHEN** a household that has a recipe named `Gulyásleves` saves another recipe named `Gulyásleves`
- **THEN** both recipes exist side by side

### Requirement: Links live in the description
There SHALL be one kind of recipe. A recipe SHALL have no separate link field; a link SHALL be kept as part of the description, stored as entered. Clients SHALL make a link in the description clickable wherever the description is shown. No data SHALL be read from the linked page.

#### Scenario: Recipe with a link
- **WHEN** a recipe is saved with the description `Innen: https://example.com/lecso`
- **THEN** the description is stored unchanged, and where it is shown the link opens the page

### Requirement: Categories are a fixed set
A recipe's categories SHALL be chosen from exactly these six, each stored as its key: főzelék (`VEGETABLE_STEW`), meat (`MEAT`), fish (`FISH`), rice (`RICE`), potato (`POTATO`), pasta (`PASTA`). Clients show a label for each key. A recipe SHALL NOT have the same category twice. Any other value SHALL be rejected with 400 `MALFORMED_REQUEST`, as defined in `specs/contract/api-errors/spec.md`, requirement "Malformed requests".

#### Scenario: Unknown category
- **WHEN** a recipe is saved with a category that is not one of the six
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Several categories
- **WHEN** a recipe is saved with the categories `VEGETABLE_STEW` and `MEAT`
- **THEN** the recipe has exactly those two categories

### Requirement: Ingredient lines
Every ingredient line SHALL have a quantity of 1–20 characters of free text, a unit and a name of 1–100 characters; all three are required. The unit SHALL be one of these, each stored as its key: g (`GRAM`), dkg (`DECAGRAM`), kg (`KILOGRAM`), ml (`MILLILITER`), dl (`DECILITER`), l (`LITER`), db (`PIECE`), ek (`TABLESPOON`), tk (`TEASPOON`), kk (`COFFEE_SPOON`), csipet (`PINCH`). Clients show a label for each key. Ingredient lines SHALL keep the order in which they were entered.

#### Scenario: Free-text quantity
- **WHEN** an ingredient line is saved with quantity `1-2`, unit `PIECE` and name `Vöröshagyma`
- **THEN** the line is stored with quantity `1-2`

#### Scenario: Missing unit
- **WHEN** an ingredient line is saved with quantity `1` and name `Só` but no unit
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Unit outside the list
- **WHEN** an ingredient line is saved with the unit `gerezd`
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Order is kept
- **WHEN** a recipe is saved with the ingredient lines Lencse, Vöröshagyma, Babérlevél in that order
- **THEN** the recipe returns them in the order Lencse, Vöröshagyma, Babérlevél

### Requirement: Deleting a recipe removes its uses
Deleting a recipe SHALL be permanent. It SHALL also delete every plan entry of that recipe, on past and future days alike, and every item of that recipe on the household's shopping list.

#### Scenario: Recipe planned on past and future days
- **WHEN** a recipe planned for last Monday and for tomorrow is deleted
- **THEN** both plan entries are deleted and both days are empty

#### Scenario: Recipe on the shopping list
- **WHEN** a recipe whose ingredients are on the shopping list is deleted
- **THEN** its items are removed from the shopping list at once, and the other recipes' items and the manual items stay unchanged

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
