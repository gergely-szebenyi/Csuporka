# Spec Delta

## MODIFIED Requirements

### Requirement: A recipe's details show everything saved in it

Tapping a recipe SHALL open its details (Figma `28:593`): its name, categories, description, and ingredient lines in their saved order, each with its quantity and unit. The description SHALL keep its line breaks. A part that the recipe does not have SHALL be left out, together with its heading.

#### Scenario: Full recipe
- **WHEN** the user opens a recipe with two categories, a description and the ingredient line Lencse, 500, g
- **THEN** the details show the name, both categories, the description, the heading "Hozzávalók" and the line "Lencse" with "500 g"

#### Scenario: Recipe with only a name
- **WHEN** the user opens a recipe that has only a name
- **THEN** the details show the name and no "Hozzávalók" heading

#### Scenario: Nothing to delete here
- **WHEN** a recipe's details are shown
- **THEN** they offer editing the recipe and no way to delete it

## REMOVED Requirements

### Requirement: Deleting a recipe needs a confirmation

**Reason**: Deleting moves from the details to the form.
**Migration**: `specs/mobile/app-recipe-form/spec.md`, requirement "Deleting a recipe needs a confirmation".

### Requirement: A failed delete keeps the recipe open

**Reason**: Deleting moves from the details to the form.
**Migration**: `specs/mobile/app-recipe-form/spec.md`, requirement "A failed delete keeps the form".
