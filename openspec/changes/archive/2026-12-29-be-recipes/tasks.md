# Tasks

## 1. Module and storage

- [x] 1.1 Create `backend/recipes` with its build file, include it in `settings.gradle.kts` and add it to `:app`; verify `./gradlew :recipes:compileKotlin` passes
- [x] 1.2 Write the migration that creates schema `recipes` and the three tables as design.md describes; verify the app context starts in `./gradlew :app:test --tests '*SchemaPlacementTest'`
- [x] 1.3 Add the domain models and `RecipeRepository`, then the entity, queries, adapter and mappers; verify `./gradlew :recipes:compileKotlin` passes
- [x] 1.4 Add the module's test application and persistence tests: save and read back, order of lines, all three scenarios of `domain-recipe` "The recipe collection is ordered by name", lookups from another household, constraint failures, deletion leaving no child row; verify `./gradlew :recipes:test` passes

## 2. Service

- [x] 2.1 Add `RecipeService` (list, read, create, update, delete) with unit tests on a fake repository and `MutableClock`, covering "Every update sets the updated time" and not-found cases; verify `./gradlew :recipes:test` passes
- [x] 2.2 Add database tests for both scenarios of "Simultaneous changes to a recipe run one after the other", with the row lock held explicitly; verify they pass, and that the deletion scenario fails when the lock is removed

## 3. Endpoints

- [x] 3.1 Add `RecipeController` and its mappers with `@ApiErrors`; verify `ApiSchemaEndToEndTest` passes with the five new endpoints
- [x] 3.2 Add `RecipeEndToEndTest` in `:app`: the five endpoints with their statuses and exact bodies, 401 without a token, 404 for a missing recipe, another household's recipe and a malformed UUID, a household and a UUID in the body being ignored, two members of one household, exact validation errors, an unknown category and unit, and the order of categories; verify `./gradlew :app:test` passes

## 4. Documentation and full check

- [x] 4.1 Update `backend/AGENTS.md` §3 and §7, mark the chunk file's open questions answered, add a note to the `be-planner`, `be-shopping` and `be-households` chunks about removing recipes and their uses, and add the new concepts to `docs/concepts.md` under Wave 3; verify the text matches the code
- [x] 4.2 Run `./gradlew build` in `backend/` and verify it passes
- [x] 4.3 Start the backend with the `local` profile against the compose database and verify that it migrates, that health is `UP`, and that `GET /api/recipes` without a token is 401
- [x] 4.4 After the user approves the commit and the push, verify with `gh run view` that the backend workflow's jobs pass

## Workflow follow-up

- Archive the change and sync its spec.
