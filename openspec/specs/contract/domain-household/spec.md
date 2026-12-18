# domain-household Specification

## Purpose

Defines the household as the owner of all shared data: its name, who may see and change its data, how concurrent changes resolve, how field rules are checked, and when the household's data is deleted.

## Requirements

### Requirement: Households have a backend-assigned identity
Every household SHALL have a UUID assigned by the backend.

#### Scenario: New household
- **WHEN** a household is created
- **THEN** it has a UUID that no other household has

### Requirement: Only shared households have a name
A personal household SHALL have no name. A household SHALL get a name when it is created as a shared household, and from then on its name SHALL be required and between 1 and 50 characters long.

#### Scenario: Personal household
- **WHEN** a new user's personal household is read
- **THEN** it has no name

#### Scenario: Creating a shared household without a name
- **WHEN** a shared household is created with an empty name
- **THEN** the request is rejected with a validation error for the name and no household is created

#### Scenario: Name over the limit
- **WHEN** a shared household is created with a name of 51 characters
- **THEN** the request is rejected with a validation error for the name and no household is created

### Requirement: Household data belongs to the household
Recipes, plan entries and the shopping list SHALL belong to a household, not to a user. Every member of the household SHALL see the same data.

#### Scenario: Member sees another member's recipe
- **WHEN** one member of a household adds a recipe
- **THEN** every other member of that household sees the recipe the next time they load the recipe collection

### Requirement: Other households' data is not found
A request that refers to a recipe, plan entry or shopping list item of another household SHALL fail exactly as if the item did not exist. The response SHALL NOT reveal that the item exists.

#### Scenario: Recipe of another household
- **WHEN** a user requests a recipe by a UUID that belongs to another household
- **THEN** the request fails with the same not-found error as for a UUID that does not exist

#### Scenario: Changing another household's data
- **WHEN** a user tries to change or delete a plan entry of another household
- **THEN** the request fails with a not-found error and nothing changes

### Requirement: All members have equal rights
Every member of a household SHALL be able to create, change and delete all of the household's data and invite others. No member SHALL have rights that another member lacks.

#### Scenario: Member deletes a recipe they did not create
- **WHEN** a member deletes a recipe that another member created
- **THEN** the recipe is deleted

### Requirement: Concurrent changes resolve as last write wins
When two changes to the same data arrive one after the other, the later one SHALL be applied over the earlier one without a version check. A change to an item that no longer exists SHALL fail with a not-found error and SHALL NOT recreate the item or change any other data.

#### Scenario: Two members edit the same recipe
- **WHEN** member A saves a recipe with the name `Lecsó` and member B then saves the same recipe with the name `Lecsó kolbásszal` without having seen A's change
- **THEN** the recipe's name is `Lecsó kolbásszal`

#### Scenario: Change to a deleted recipe
- **WHEN** member A deletes a recipe and member B then saves a change to that recipe
- **THEN** B's change fails with a not-found error and the recipe is not recreated

### Requirement: Field rules are checked on both sides
Clients SHALL NOT send data that breaks a field rule in the domain specs: a required text or list left empty, a value outside its limits, or a value outside its fixed list. The backend SHALL check the same rules and store no part of a rejected request. It SHALL reject an empty required value or a value outside its limits with a validation error naming the field, and a value outside its fixed list as a malformed request, as defined in `specs/contract/api-errors/spec.md`.

#### Scenario: Client blocks invalid data
- **WHEN** a user enters a recipe name of 101 characters
- **THEN** the client does not send the request

#### Scenario: Backend rejects invalid data
- **WHEN** the backend receives a recipe with an ingredient line whose quantity is `""`
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and a `REQUIRED` field error for that line's quantity, and nothing is stored

### Requirement: A household ends with its last member
When a member deletes their account and other members remain, the household and all its data SHALL stay with the remaining members. When the last member deletes their account, the household and all its recipes, plan entries and shopping list SHALL be permanently deleted.

#### Scenario: Member leaves through account deletion
- **WHEN** one member of a three-member household deletes their account
- **THEN** the other two members still see all of the household's recipes, plan entries and shopping list

#### Scenario: Last member deletes their account
- **WHEN** the only member of a household deletes their account
- **THEN** the household and all of its recipes, plan entries and shopping list items are deleted and cannot be restored
