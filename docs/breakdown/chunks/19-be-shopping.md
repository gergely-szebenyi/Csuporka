# Backend shopping list

| | |
|---|---|
| ID | `be-shopping` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 5 |
| Depends on | `be-planner` |
| Unlocks | `app-shopping-connect`, `be-households` |

## Goal
Generate and store the household shopping list from planned meals (with/without ingredient lists), item check-off, regeneration rules.

## In scope
- Generate and store the household shopping list from planned meals
- Recipes with ingredients vs. without (name, description)
- Manual items (`openspec/specs/contract/domain-shopping-list`, "Manual items")
- Item check-off
- Regeneration rules

## Out of scope
- Ingredient extraction from URLs (excluded)

## Builds on
- Plan data from `be-planner`

## Provides
- Stored shopping list for the household (merged on join by `be-households`)

## Done when
- Integration tests: generation for recipes with and without ingredients, manual items, storage, check-off, regeneration

## Decisions from the breakdown
- Stored list with check-off, owned by the household

## Open questions for the deep-dive session
- Date range of the list
- Ingredient aggregation across recipes (likely none, grouped per recipe)
- Regenerate vs. keep checked items (also moved here from `contract`)
- What regeneration does to manual items

## Notes from `contract-auth-recipe-api`
- This chunk adds its own request and response types, paths, limits and validators to `contract/` in its own change, following `contract/AGENTS.md` §4 (`<Area>Paths`, `<Area>Limits`, `validate<Request>()`), and settles their open questions in the same interview (`openspec/changes/archive/2026-12-19-contract-auth-recipe-api/decisions.md` D2)

## Notes from `be-recipes`
- Deleting a recipe must also remove its items from the shopping list (`openspec/specs/contract/domain-recipe`, "Deleting a recipe removes its uses"), with the mechanism `be-planner` chose

## Notes from `app-shopping-ui`
- What the app expects (`openspec/changes/app-shopping-ui/decisions.md`): the list covers today and the next six days; loading it brings it up to date with the plan (D2); an unchanged ingredient keeps its check mark and manual items stay (D3); the planned recipes come with description and days, also without ingredients (D6); manual items are deleted by a set of IDs (D8)
