# Backend weekly planner

| | |
|---|---|
| ID | `be-planner` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 4 |
| Depends on | `be-recipes` |
| Unlocks | `app-planner-connect`, `be-notifications`, `be-shopping` |

## Goal
Household meal plan: day assignments, assigning a recipe to N consecutive days, one-week-ahead limit, history backwards by date range, data for variety indicators.

## In scope
- Household meal plan: recipe per day
- Assign recipe to a day and N consecutive days
- Enforce the one-week-ahead limit
- Random plan generation from the household's recipes (D34 in `openspec/changes/archive/2026-12-17-core-domain-model/decisions.md`): two days per recipe, greatest variety, stays inside the planning window (a recipe whose second day would fall outside gets one day)
- History backwards by date range (`openspec/specs/contract/api-conventions`, "Lists are returned whole")
- The plan response carries today as the backend decides it (`openspec/specs/contract/api-conventions`, "The backend's clock decides today")
- Data needed for variety indicators

## Out of scope
- Shopping list (`be-shopping`)
- Reminders (`be-notifications`)
- Merging plans on join (`be-households`)

## Builds on
- Recipes from `be-recipes`; principal and test helpers from `be-common`

## Provides
- Plan data for shopping lists, reminders and merge

## Done when
- Integration tests: multi-day assignment, limit enforcement, history by date range, today in the plan response, household scoping

## Decisions from the breakdown
- One plan per household, shared by all members

## Open questions for the deep-dive session
- The longest date range of one request: when the app reloads, it asks for all past days on the screen at once, and each tap on "korábbi napok" adds seven (`app-planner-history` D7)
- Conflicts when consecutive days are already assigned
- One or several meals per day (brief implies one)
- Random plan generation: which days it fills, whether it replaces existing entries, saving vs. preview, how variety is measured, recipes without categories, too few recipes
- Whether variety icons are computed client- or server-side (moved from `contract`)
- ~~Timezone basis for 'today'~~ Answered: Europe/Budapest (`openspec/specs/contract/domain-plan`)

## Notes from `contract-auth-recipe-api`
- This chunk adds its own request and response types, paths, limits and validators to `contract/` in its own change, following `contract/AGENTS.md` §4 (`<Area>Paths`, `<Area>Limits`, `validate<Request>()`), and settles their open questions in the same interview (`openspec/changes/archive/2026-12-19-contract-auth-recipe-api/decisions.md` D2)

## Notes from `be-recipes`
- Deleting a recipe must also delete its plan entries, on past and future days (`openspec/specs/contract/domain-recipe`, "Deleting a recipe removes its uses"). `:recipes` deletes only its own rows and publishes no event; this chunk chooses the mechanism. Modules do not reference each other's schema, so a foreign key with cascade is not an option
- `:recipes` offers no interface to other modules yet; this chunk adds what it needs to read recipes
