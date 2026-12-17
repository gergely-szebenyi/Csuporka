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
- Regenerate vs. keep checked items
- What regeneration does to manual items
