# Tasks

## 1. Auth types

- [x] 1.1 Add `AuthProvider`, `SignInRequestDto`, `RefreshRequestDto` and `TokenPairDto` in `.auth` with KDoc, and `auth/AuthDtoTest` with the exact JSON of each in both directions and the rejection of `FACEBOOK` and `google` as providers; verify with `./gradlew jvmTest` from `contract/`
- [x] 1.2 Add `AuthPaths` (`SIGN_IN`, `REFRESH`, `LOGOUT`, with method, body and success status in KDoc, 200 for sign-in and refresh) and `auth/AuthPathsTest` checking the exact strings; verify with `./gradlew jvmTest`
- [x] 1.3 Add `validateSignIn` and `validateRefresh` and `auth/AuthValidationTest` covering the "Sign-in and refresh requests are checked only for empty values" scenarios of `specs/contract/contract-validation`, plus a no-break-space-only value and a valid request with no errors; verify with `./gradlew jvmTest`

## 2. Recipe types

- [x] 2.1 Add `IngredientLineDto`, `RecipeRequestDto`, `RecipeDto`, `RecipeSummaryDto` and `RecipeListDto` in `.recipe` with KDoc, and `recipe/RecipeDtoTest` with the exact JSON of each in both directions, empty description and lists written as `""` and `[]`, and a request without `description` failing to read; verify with `./gradlew jvmTest`
- [x] 2.2 Add `RecipePaths` (`RECIPES`, `RECIPE`, `recipe(id)`, with methods, bodies and statuses in KDoc) and `recipe/RecipePathsTest` checking the exact strings and that `recipe(id)` of a UUID parsed from uppercase is the `RECIPE` template filled with the lowercase UUID; verify with `./gradlew jvmTest`
- [x] 2.3 Add `RecipeLimits` and `validateRecipe` and `recipe/RecipeValidationTest` covering every recipe scenario of `specs/contract/contract-validation` ("A valid request has no field errors", "The recipe validator checks every recipe field rule", "Field errors come in a fixed order") plus empty/1 and max/max+1 for name, quantity and ingredient name, 5000/5001 for the description and 50/51 lines; verify with `./gradlew jvmTest`

## 3. Documentation and breakdown

- [x] 3.1 Update `contract/AGENTS.md` (current state; §4 rules for `<Area>Paths`, `<Area>Limits` and `validate<Request>()`; each `be-*` chunk adds its own area) and copy it to `contract/CLAUDE.md`; verify `diff contract/AGENTS.md contract/CLAUDE.md` is empty
- [x] 3.2 Update `docs/breakdown/chunks/01-contract.md` ("In scope", "Provides", "Done when", the two moved open questions) and add the notes from design.md to the chunk files of `be-auth`, `be-recipes`, `be-planner`, `be-notifications`, `be-shopping` and `be-households`; verify by reading each changed section against D2 and design.md "Documentation and breakdown"

## 4. Verification

- [x] 4.1 Run `./gradlew build` in `contract/` and verify every target compiles and the JVM and iOS simulator tests all pass
- [x] 4.2 Run `./gradlew jvmJar jvmTest --rerun-tasks` (as CI does) and `openspec validate contract-auth-recipe-api --strict`, and verify both succeed

## Workflow follow-up

- Commit, push, and check that the contract CI run is green.
- Archive the change and sync its specs into `openspec/specs/contract/`.
