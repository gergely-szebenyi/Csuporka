# Spec Delta

## MODIFIED Requirements

### Requirement: At most one plan entry per day
A household SHALL have at most one plan entry for any date. A request that would create a second entry for a date SHALL be rejected; the existing entry SHALL stay unchanged and no entry SHALL be created.

#### Scenario: Day already planned
- **WHEN** a recipe is planned for a date that already has a plan entry
- **THEN** the request is rejected with 409 `DAY_ALREADY_PLANNED`, as defined in `specs/contract/api-errors/spec.md`, and the existing entry is unchanged

#### Scenario: Same day planned at the same time
- **WHEN** ten requests to plan a recipe for the same empty date are sent at once
- **THEN** exactly one plan entry is created and the other nine are rejected with 409 `DAY_ALREADY_PLANNED`

### Requirement: Plan entries change only within the planning window
Plan entries SHALL be created or deleted only for dates from today to today + 6 days. Dates before today SHALL be read-only. A request for a date outside this window SHALL be rejected, and nothing SHALL change. Plan entries on past dates SHALL be kept and remain readable, unless their recipe is deleted, as defined in `specs/contract/domain-recipe/spec.md`, requirement "Deleting a recipe removes its uses".

#### Scenario: Last day of the window
- **WHEN** today is Monday and a recipe is planned for next Sunday
- **THEN** the plan entry is created

#### Scenario: Beyond the window
- **WHEN** today is Monday and a recipe is planned for next Monday
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and an `OUT_OF_RANGE` field error for the date, and nothing is created

#### Scenario: Planning a past day
- **WHEN** today is Monday and a recipe is planned for last Friday
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and an `OUT_OF_RANGE` field error for the date, and nothing is created

#### Scenario: Past day
- **WHEN** today is Monday and a plan entry for last Friday is deleted
- **THEN** the request is rejected with 409 `PAST_DAY_READ_ONLY`, as defined in `specs/contract/api-errors/spec.md`, and the entry stays
