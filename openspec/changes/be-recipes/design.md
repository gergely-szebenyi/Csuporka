# Design

## Context

`:identity` is the only business module so far and has no endpoint; the only controllers are the probe endpoints of `:app`'s tests. `:common` already reads and writes the contract's types, maps exceptions to problems, checks tokens and passes `CurrentUser` to controllers. See proposal.md for the motivation.

## Goals / Non-Goals

**Goals:**
- A first complete feature module that `be-planner` and `be-shopping` can copy.
- No rule checked twice: field rules only in the contract's validator, ownership only in the queries.

**Non-Goals:**
- An interface for other modules to read recipes; `be-planner` adds what it needs.

## Decisions

**Module (D2).** `backend/recipes` applies `csuporka.backend.spring.module` and `csuporka.backend.spring.jpa`, and adds the web MVC and security dependencies its controller needs. Packages:
- `recipes.domain`: `Recipe` (ID, household ID, name, description, ingredient lines, categories as a set, created and updated times), `IngredientLine`, `RecipeSummary`, and the interface `RecipeRepository`. Units and categories are the contract's enums, as `User` uses the contract's `AuthProvider`.
- `recipes.service`: `RecipeService` with the five operations. It takes the household ID as a parameter, assigns UUIDs, reads the injected `Clock` and holds the transactions.
- `recipes.infra`: entities, the Spring Data interface, the adapter and mappers.
- `recipes.api`: `RecipeController` and the mappers between contract types and domain models.

**Migration (D3, D4, D6).** `recipes/src/main/resources/db/migration/recipes/V<time of writing>__create_recipe_tables.sql` creates schema `recipes` and:
- `recipes`: `id uuid` primary key; `household_id uuid not null`; `name text collate "hu-x-icu" not null`, 1–100 characters; `description text not null`, at most 5000 characters; `created_at` and `updated_at` as `timestamptz not null`. Index on `household_id`.
- `recipe_ingredients`: `recipe_id`, `position`, `quantity` (1–20 characters), `unit` (one of the 11 keys), `name` (1–100 characters); primary key `(recipe_id, position)`.
- `recipe_categories`: `recipe_id`, `category` (one of the six keys); primary key `(recipe_id, category)`.

Both child tables reference `recipes.recipes` with `on delete cascade`. `char_length` counts code points and the validator counts UTF-16 units, so everything the validator accepts also passes the constraints. The constraints are a safety net, not a second validation.

**Entity.** `RecipeEntity` is `Persistable` like the identity entities. Lines and categories are lazy element collections: they have no life of their own and are always replaced whole, which matches the update rule.

**Queries.** Every lookup is by recipe ID and household ID together, so another household's recipe is simply not found.
- Collection: one query that fetches the recipes with their categories, ordered by name, created time and ID. The column's collation gives the Hungarian order.
- One recipe: one query that fetches lines and categories with it, so a read never mixes the state before and after an update.
- For update and delete: the recipe row with a pessimistic write lock (D7). A request that waited for a deletion finds no row and ends in `NotFoundException`.

**Controller.** Mappings use the `RecipePaths` constants. Create and update call `validateRecipe` and throw `FieldValidationException` before the service is called, so an invalid body is 400 also when the recipe does not exist. Codes beyond the shared ones are declared with `@ApiErrors`. Categories are sorted by the enum's order when mapped to the response (D5).

**JSON converter (D12).** A `ServerHttpMessageConvertersCustomizer` in `:common`'s `JacksonConfig` removes `KotlinSerializationJsonHttpMessageConverter` from the server's converters. A probe test sends an unknown field in a contract type.

**Tests (D10).** The module's persistence tests follow `IdentityPersistenceTest`: own test application, real migration, no test transaction. The race tests hold the row lock in one transaction, start the second request, check that it waits, and only then commit; they do not rely on timing alone.

## Risks / Trade-offs

- [Without a foreign key, a recipe could name a household that does not exist] → The household ID only ever comes from `CurrentUser`; `be-households` must delete a household's recipes with it.
- [Fetching lines and categories in one query multiplies rows, at most 50 × 6] → Small, and it keeps the read consistent.
- [The ICU version of a database server decides the exact order, and an upgrade can change it] → No index uses the collation, so nothing can become corrupt; the tests check the contract's scenarios.

## Migration Plan

The migration only adds a schema and tables. No database holds real data yet; rollback is dropping the schema `recipes`.
