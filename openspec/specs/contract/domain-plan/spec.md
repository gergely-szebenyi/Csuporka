# domain-plan Specification

## Purpose

Defines the household's meal plan: plan entries that put a recipe on a date, how many a day can have, which time zone decides "today", and which days can be changed.

## Requirements

### Requirement: Plan entries
The plan SHALL consist of plan entries. Every plan entry SHALL have a UUID assigned by the backend, a calendar date without a time of day, and one recipe of the same household. The backend SHALL set its created and updated times in UTC.

#### Scenario: Recipe planned for three days
- **WHEN** a recipe is planned for Monday, Tuesday and Wednesday
- **THEN** three plan entries exist, one per date, each with its own UUID

### Requirement: At most one plan entry per day
A household SHALL have at most one plan entry for any date. A request that would create a second entry for a date SHALL be rejected; the existing entry SHALL stay unchanged and no entry SHALL be created.

#### Scenario: Day already planned
- **WHEN** a recipe is planned for a date that already has a plan entry
- **THEN** the request is rejected with 409 `DAY_ALREADY_PLANNED`, as defined in `specs/contract/api-errors/spec.md`, and the existing entry is unchanged

#### Scenario: Same day planned at the same time
- **WHEN** ten requests to plan a recipe for the same empty date are sent at once
- **THEN** exactly one plan entry is created and the other nine are rejected with 409 `DAY_ALREADY_PLANNED`

### Requirement: Today is decided in Budapest time
"Today" SHALL be the current calendar date in the Europe/Budapest time zone, for every user and every device, wherever they are.

#### Scenario: Shortly after midnight in Budapest
- **WHEN** it is 00:30 on Wednesday in Budapest and 23:30 on Tuesday on the user's device
- **THEN** today is Wednesday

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

### Requirement: Removing a plan entry keeps the recipe
Deleting a plan entry SHALL be permanent and SHALL remove only that entry. The recipe and the household's other plan entries of the same recipe SHALL stay.

#### Scenario: One day of a multi-day recipe
- **WHEN** a recipe is planned for Monday, Tuesday and Wednesday and the Tuesday entry is deleted
- **THEN** the Monday and Wednesday entries stay and the recipe stays in the collection
