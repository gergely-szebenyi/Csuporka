# backend-recipes Specification

## Purpose

Defines what the backend guarantees about a household's stored recipes beyond the shared contract: the order of categories, when the updated time changes, and how simultaneous changes to one recipe behave.

## Requirements

### Requirement: Categories are returned in the order of the fixed list
Every response SHALL list a recipe's categories in the order in which `specs/contract/domain-recipe/spec.md`, requirement "Categories are a fixed set", lists them, whatever order the request sent them in.

#### Scenario: Categories sent in another order
- **WHEN** a recipe is saved with the categories `PASTA`, `MEAT`
- **THEN** the response, a later read and the recipe collection all list them as `MEAT`, `PASTA`

### Requirement: Every update sets the updated time
A created recipe's updated time SHALL equal its created time. Every successful update SHALL set the updated time to the time of the update, also when the sent values equal the stored ones.

#### Scenario: New recipe
- **WHEN** a recipe is created
- **THEN** its created and updated times are equal

#### Scenario: Update with the same values
- **WHEN** a recipe is updated five minutes after its creation with exactly the values it already has
- **THEN** its updated time is five minutes after its created time

### Requirement: Simultaneous changes to a recipe run one after the other
When several requests change or delete the same recipe at the same time, the backend SHALL carry them out one after the other, so that a stored recipe never mixes the values of two updates.

#### Scenario: Two updates at once
- **WHEN** two updates of the same recipe, each with its own name, ingredient lines and categories, run at the same time
- **THEN** both succeed, and the stored recipe has the name, the ingredient lines and the categories of one of them, not a mix

#### Scenario: Update during a deletion
- **WHEN** an update of a recipe arrives while a deletion of the same recipe is being carried out
- **THEN** the update gets 404 `NOT_FOUND`, and the recipe stays deleted with no ingredient line or category left behind
