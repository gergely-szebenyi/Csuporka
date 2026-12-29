# Proposal

## Why

Nothing in the app can be used without recipes: the plan and the shopping list are built from them. The contract has described the recipe endpoints since `contract-auth-recipe-api`, but the backend does not have them yet.

## What Changes

- New backend module `:recipes` with its own schema `recipes` and three tables (D2–D4).
- Five endpoints, as the contract's `RecipePaths` describes them: list the collection, read, create, update and delete a recipe. All need an access token and work only inside the caller's household.
- The collection comes in Hungarian alphabetical order, sorted by the database (D6). Categories come in the order of the fixed list (D5).
- Simultaneous changes to one recipe run one after the other (D7).
- Unit, persistence and end-to-end tests (D10); `backend/AGENTS.md`, the chunk file and `docs/concepts.md` are updated (D11).

## Capabilities

### New Capabilities
- `backend/backend-recipes`: what the backend guarantees about stored recipes beyond the contract: the order of categories, when the updated time changes, and how simultaneous changes to one recipe behave.

### Modified Capabilities

None.

### Contract requirements

Implements:
- `specs/contract/domain-recipe`: "Recipe fields", "Recipe names need not be unique", "Links live in the description" (storing the description unchanged), "Categories are a fixed set", "Ingredient lines", "The recipe collection is ordered by name"
- `specs/contract/domain-recipe`, "Deleting a recipe removes its uses": only that the deletion is permanent; plan entries and shopping list items come with `be-planner` and `be-shopping` (D9)
- `specs/contract/domain-household`, for recipes: "Household data belongs to the household", "Other households' data is not found", "All members have equal rights", "Concurrent changes resolve as last write wins", "Field rules are checked on both sides" (backend side)
- `specs/contract/contract-validation`: "Both sides check requests with the contract's validators" (backend side, recipes)
- `specs/contract/api-conventions`, for recipes: "Updates replace the whole item", "Created items belong to the caller's household", "Success responses", "Lists are returned whole"

Depends on:
- `specs/contract/api-errors`: "Missing items are not found", "Items deleted during a request", "Error precedence", "Malformed requests"
- `specs/contract/api-auth-tokens`: "Only sign-in and refresh are public"

## Impact

- New Gradle module `backend/recipes`, included in `settings.gradle.kts` and added to `:app`.
- One new migration; every database gets the schema `recipes` at the next start.
- The OpenAPI schema gains the five endpoints.
- `:common` leaves Jackson as the only JSON converter, so that the contract's types follow the backend's JSON settings (D12).
- No contract change, no new library, no configuration value.
