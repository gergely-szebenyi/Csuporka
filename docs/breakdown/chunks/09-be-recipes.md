# Backend recipes

| | |
|---|---|
| ID | `be-recipes` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 3 |
| Depends on | `be-common` |
| Unlocks | `app-recipes-connect`, `be-planner` |

## Goal
Recipe CRUD scoped to the user's household: one kind of recipe (a link goes in the description), optional description and ingredient list, variety categories (főzelék, meat, fish, rice, potato, pasta).

## In scope
- Recipe CRUD scoped to the caller's household
- One kind of recipe; a link is kept in the description (no fetching)
- Optional description and ingredient list
- Variety categories: főzelék, meat, fish, rice, potato, pasta

## Out of scope
- Merging recipes on household join (`be-households`)
- Fetching or parsing recipe URLs (excluded)

## Builds on
- Authenticated principal and household id, error handling and test helpers from `be-common`

## Provides
- Recipes that the planner and shopping list reference

## Done when
- Integration tests: CRUD, household scoping (no cross-household access), validation

## Decisions from the breakdown
- Recipes belong to the household, not the individual user

## Open questions for the deep-dive session
- Ingredient structure (free text lines vs. name/quantity/unit)
- Delete semantics when a recipe is used in the plan
- Category assignment UX: manual multi-select?
- Recipe images (likely out of scope)

## Notes from `contract-auth-recipe-api`
- The recipe types, paths, limits and validator come from `contract/` (`.recipe`): `RecipeRequestDto` for create and update, `RecipeDto`, `RecipeListDto` of `RecipeSummaryDto`, `RecipePaths`, `RecipeLimits`. The controllers call `validateRecipe` and answer its field errors unchanged with 400 `VALIDATION_FAILED`, never checking the same rules a second way (`openspec/specs/contract/contract-validation`)
- The collection order (Hungarian alphabetical by name, then created time, then UUID) is defined in `openspec/specs/contract/domain-recipe`, "The recipe collection is ordered by name"; this chunk chooses where to sort and tests its scenarios
