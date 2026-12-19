# Spec Delta

## MODIFIED Requirements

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
