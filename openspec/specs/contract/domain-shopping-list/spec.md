# domain-shopping-list Specification

## Purpose

Defines the household's stored shopping list: that each household has exactly one, what its items carry, manual items, and that their checked state is shared by all members. How the list is generated and regenerated, and what that does to manual items, is defined by the shopping feature, not here.

## Requirements

### Requirement: Each household has one shopping list
Every household SHALL have exactly one shopping list, and it SHALL be stored rather than computed on each request. All members SHALL see the same list.

#### Scenario: Two members open the list
- **WHEN** two members of the same household load the shopping list
- **THEN** both see the same items

### Requirement: Shopping list items
Every shopping list item SHALL have a UUID assigned by the backend and a checked state. Every item SHALL either come from a recipe and refer to that recipe, or be a manual item that refers to no recipe. The backend SHALL set its created and updated times in UTC. A removed item SHALL be deleted permanently.

#### Scenario: Item from a recipe
- **WHEN** an item from the recipe `Lencsefőzelék` is added to the list
- **THEN** it has its own UUID and refers to `Lencsefőzelék`

### Requirement: Manual items
A member SHALL be able to add an item by hand. A manual item SHALL hold one required line of free text of 1–100 characters and SHALL refer to no recipe. A household's shopping list SHALL hold at most 100 manual items; a request that would add the 101st SHALL be rejected and nothing SHALL be stored.

#### Scenario: Adding a manual item
- **WHEN** a member adds the manual item `2 csomag WC-papír`
- **THEN** the item is on the list with that text, its own UUID and no recipe

#### Scenario: Empty text
- **WHEN** a manual item is added with empty text
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and a `REQUIRED` field error for the text, and nothing is stored

#### Scenario: Limit reached
- **WHEN** the list already holds 100 manual items and a member adds another
- **THEN** the request is rejected with 409 `LIMIT_REACHED`, as defined in `specs/contract/api-errors/spec.md`, and the list still holds 100 manual items

#### Scenario: Last free place taken at the same time
- **WHEN** the list holds 99 manual items and ten add requests are sent at once
- **THEN** exactly one is stored, the other nine are rejected with 409 `LIMIT_REACHED`, and the list holds 100 manual items

### Requirement: Checked state is shared
Checking or unchecking an item SHALL be stored, and every member of the household SHALL see the same checked state.

#### Scenario: Member checks an item
- **WHEN** one member checks an item and another member then loads the list
- **THEN** the other member sees the item as checked
