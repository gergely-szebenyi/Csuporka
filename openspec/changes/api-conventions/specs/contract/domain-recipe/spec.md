# Spec Delta

## MODIFIED Requirements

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

### Requirement: Categories are a fixed set
A recipe's categories SHALL be chosen from exactly these six: főzelék, meat, fish, rice, potato, pasta. Each category is stored as its key, and clients show its label. A recipe SHALL NOT have the same category twice. Any other value SHALL be rejected with 400 `MALFORMED_REQUEST`, as defined in `specs/contract/api-errors/spec.md`, requirement "Malformed requests".

#### Scenario: Unknown category
- **WHEN** a recipe is saved with a category that is not one of the six
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Several categories
- **WHEN** a recipe is saved with the categories főzelék and meat
- **THEN** the recipe has exactly those two categories

### Requirement: Ingredient lines
Every ingredient line SHALL have a quantity of 1–20 characters of free text, a unit and a name of 1–100 characters; all three are required. The unit SHALL be one of: g, dkg, kg, ml, dl, l, db, ek, tk, kk, csipet. The unit is stored as its key, and clients show its label. Ingredient lines SHALL keep the order in which they were entered.

#### Scenario: Free-text quantity
- **WHEN** an ingredient line is saved with quantity `1-2`, unit db and name `Vöröshagyma`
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
