# Decisions: be-recipes

Chunk: be-recipes
Chosen by the agent on 2026-12-29 at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed. Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.

## Summary

This change adds the recipe endpoints the contract already describes: list, read, create, update and delete, always inside the caller's household. It brings a new business module `:recipes` with its own schema, the recipe tables and the first real feature endpoints of the backend. The contract does not change.

## Decisions

### D1: Scope

- **Question**: Is the chunk one change or several?
- **Decision**: One change, `be-recipes`, for the whole chunk.
- **Alternatives**: storage first, endpoints second.
- **Why**: chosen by the agent at the user's request. The contract is already fixed, and the tables cannot be tried by hand without the endpoints.
- **Depends on**: none

### D2: Module

- **Question**: Where does the recipe code live?
- **Decision**: A new business module `:recipes` (package `com.prekogdevs.csuporka.backend.recipes`, with `api`, `service`, `domain` and `infra`), schema `recipes`. It depends on `:common` only.
- **Alternatives**: one module for recipes, plan and shopping list.
- **Why**: chosen by the agent at the user's request. `be-common-users` D3 already names `recipes` as the example of a later module.
- **Depends on**: none

### D3: Household reference

- **Question**: How does a recipe refer to its household?
- **Decision**: A plain `household_id` UUID column, not null and indexed, without a foreign key to `identity.households`. The value always comes from the authenticated user, never from the request.
- **Alternatives**: a foreign key across the two schemas.
- **Why**: chosen by the agent at the user's request. The `spring-persistence-jpa` skill forbids foreign keys across module schemas; the module's tests and migrations stay independent of `:identity`.
- **Depends on**: D2

### D4: Tables

- **Question**: How are ingredient lines and categories stored?
- **Decision**: Three tables: `recipes`, `recipe_ingredients` (one row per line with its position) and `recipe_categories` (one row per category). The two child tables refer to the recipe with `ON DELETE CASCADE`. Check constraints repeat the text limits and the fixed lists of units and categories.
- **Alternatives**: JSON or array columns on the recipe row.
- **Why**: chosen by the agent at the user's request. Plain relational tables are checked by the database and are the common way to do it.
- **Depends on**: D2

### D5: Order of categories in a response

- **Question**: In what order are a recipe's categories returned?
- **Decision**: In the order of the fixed list (`VEGETABLE_STEW`, `MEAT`, `FISH`, `RICE`, `POTATO`, `PASTA`), whatever order they were sent in.
- **Alternatives**: the order they were sent in; no defined order.
- **Why**: chosen by the agent at the user's request. Categories are a set, and a fixed order keeps the app's labels in the same place on every screen.
- **Depends on**: D4

### D6: Where the collection is sorted

- **Question**: Where is the Hungarian order applied (chunk note)?
- **Decision**: In Postgres: the `name` column has the ICU collation `hu-x-icu`, and the query orders by name, created time and UUID.
- **Alternatives**: sorting in Kotlin with a Java or ICU4J collator.
- **Why**: chosen by the agent at the user's request. It needs no new library.
- **Depends on**: D4

### D7: Changes at the same time

- **Question**: What happens when two requests change the same recipe at once?
- **Decision**: Update and delete lock the recipe row first (`SELECT ... FOR UPDATE`), so they run one after the other. The later update wins as a whole; an update that finds the recipe deleted gets 404. No version column.
- **Alternatives**: optimistic locking with `@Version` (the contract has no such conflict); no lock (an update racing a delete could end in a 500).
- **Why**: chosen by the agent at the user's request, from `domain-household` "Concurrent changes resolve as last write wins" and `api-errors` "Items deleted during a request".
- **Depends on**: D4

### D8: Updated time

- **Question**: When does the updated time change?
- **Decision**: On every successful update, even when the sent values equal the stored ones. At creation it equals the created time.
- **Alternatives**: only when a value really differs.
- **Why**: chosen by the agent at the user's request. It needs no comparison.
- **Depends on**: none

### D9: Uses of a deleted recipe

- **Question**: What does deleting a recipe do while plan entries and the shopping list do not exist yet (chunk open question)?
- **Decision**: It deletes the recipe with its lines and categories. `be-planner` and `be-shopping` add the removal of their own rows, as `domain-recipe` "Deleting a recipe removes its uses" requires, and choose the mechanism.
- **Alternatives**: publish a deletion event now that nobody listens to.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D10: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Unit tests of the service with a fake repository and a movable clock; persistence tests of the module on the Testcontainers Postgres, including the Hungarian order and the two races of D7; end-to-end tests of all five endpoints in `:app`, including household scoping and the exact validation errors.
- **Alternatives**: end-to-end tests only.
- **Why**: chosen by the agent at the user's request, from `backend/AGENTS.md` §7
- **Depends on**: D2

### D11: Learning notes

- **Question**: Where do the new concepts of this change go?
- **Decision**: Into `docs/concepts.md`, one sentence each, under a new Wave 3 heading.
- **Alternatives**: none offered
- **Why**: the user asked on 2026-12-29 to have new topics worth learning collected while the app is built
- **Depends on**: none

### D12: JSON converter

- **Question**: Which JSON converter reads the contract's request types? (Found by the end-to-end tests: a recipe with an unknown field was rejected with 400.)
- **Decision**: Only Jackson. `:common` removes Spring's kotlinx.serialization converter, which took every `@Serializable` type before Jackson and ignored the backend's settings.
- **Alternatives**: give Spring's converter the contract's `ContractJson`.
- **Why**: chosen by the agent during implementation. `api-conventions` "Unknown fields are ignored" requires it, and with one converter all types follow the same strict rules that `be-common-errors` set and tested.
- **Depends on**: none

## Facts

- Paths, methods, statuses, bodies, limits and the validator exist: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/recipe/`.
- Ingredients are quantity, unit and name: `openspec/specs/contract/domain-recipe/spec.md`, "Ingredient lines". This answers the chunk's ingredient question.
- Another household's recipe is answered like a missing one: `openspec/specs/contract/domain-household/spec.md`, "Other households' data is not found".
- The household comes from the database on every request, in `CurrentUser.householdId`: `backend/common/src/main/kotlin/com/prekogdevs/csuporka/backend/common/security/CurrentUser.kt`.
- Local, CI and test databases run `postgres:17` (Debian, with ICU): `backend/compose.yaml`.

## Out of scope

- Plan entries (`be-planner`), shopping list (`be-shopping`), merging or deleting a household's recipes (`be-households`).
- Recipe images, search, reading data from links.
- The app's screens and data source (`app-recipes-ui`, `app-recipes-connect`).

## Deferred

- How the plan and the shopping list drop a deleted recipe: in `be-planner` and `be-shopping`.
- Text containing the character U+0000, which Postgres cannot store: accepted as a failing request in the review of `api-conventions`; not handled here.
