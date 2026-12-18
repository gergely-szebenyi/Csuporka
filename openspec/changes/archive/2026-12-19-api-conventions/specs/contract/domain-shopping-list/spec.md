# Spec Delta

## MODIFIED Requirements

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
