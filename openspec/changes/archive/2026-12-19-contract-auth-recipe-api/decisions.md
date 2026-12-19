# Decisions: contract-auth-recipe-api

Chunk: `contract` (third slice: auth payloads, recipe endpoints, shared recipe limits and validator)
Confirmed by the user on 2026-12-19.

## Summary

This change adds to `contract/` the request and response types and paths of the sign-in, refresh and logout endpoints and of the recipe endpoints, the recipe field limits as constants, and shared validators that the backend and the app both run. It adds the spec `specs/contract/contract-validation`, the order of the recipe collection to `domain-recipe`, and the nonce rule for sign-in to `api-auth-tokens`. The DTOs of the plan, shopping list, household, notifications and account are added to `contract/` later by the `be-*` chunk that builds each feature, and this change updates the breakdown to say so.

## Decisions

### D1: Scope

- **Question**: What should this third contract change cover? The recipe and token rules are fully specified; the plan, shopping list, household and notification endpoints still have open feature questions (random plan generation, list regeneration, invite lifetime).
- **Decision**: The payloads of sign-in, refresh and logout, the recipe endpoints, and the recipe field limits with their validator. No other domain.
- **Alternatives**: Every domain now, settling the open questions of `be-planner`, `be-shopping`, `be-households` and `be-notifications` in this interview; auth payloads and shared limits only.
- **Why**: not given. The recommended small option; waves 2–3 (`be-common`, `app-api-client`, `be-auth`, `be-recipes`) build on exactly this.
- **Depends on**: none

### D2: Where the other domains' DTOs come from

- **Question**: Who adds the DTOs that this change leaves out (plan, shopping list, household, notifications, account) to `contract/`?
- **Decision**: The `be-*` chunk that builds the feature, in its own change, together with the backend code and in the same interview that settles the feature's questions. This change updates `docs/breakdown/chunks/01-contract.md` ("In scope", "Provides", "Done when") and the chunk files of `be-auth`, `be-planner`, `be-notifications`, `be-shopping` and `be-households` to match.
- **Alternatives**: A separate small `contract` change before each `be-*` chunk.
- **Why**: not given. One interview and one place per feature.
- **Depends on**: D1

### D3: Paths and methods

- **Question**: How does the contract describe endpoint paths and HTTP methods? Spring's mapping annotations accept only compile-time string constants.
- **Decision**: One `object` per area with `const val` path strings, such as `RecipePaths.RECIPE = "/api/recipes/{recipeId}"`, which the backend's Spring annotations use directly, and a helper function that fills in the identifier for the app, such as `RecipePaths.recipe(id)`. The HTTP method is stated in the KDoc and set by the backend's annotation.
- **Alternatives**: `Endpoint<Request, Response>(method, path)` descriptors, which Spring cannot use in annotations, so the backend repeats the strings and a test compares them; Ktor Resources (`@Resource` classes), which Spring cannot use either and which add a Ktor dependency to the contract.
- **Why**: not given
- **Depends on**: none

### D4: Shared limits and validation

- **Question**: Where do the shared field limits live, and who checks them?
- **Decision**: The contract holds the limits as constants and provides pure Kotlin validator functions. The backend and the app both call them, so counting (`String.length`, `isBlank()`) and the rule that `REQUIRED` wins cannot drift apart.
- **Alternatives**: Constants only, with each side writing its own check; nothing in the contract, with each side taking the numbers from the spec.
- **Why**: not given
- **Depends on**: none

### D5: Validator result

- **Question**: What does a validator, such as `validateRecipe(request)`, return?
- **Decision**: `List<FieldErrorDto>`, empty when the request is valid, otherwise the field errors exactly as they go into a 400 response (path, code, min, max). The backend puts them into the `ProblemDto` unchanged; the app picks its own text from the codes. The errors come in the order of the fields in the request type, and list items in index order.
- **Alternatives**: A separate `FieldViolation` type that each side maps to `FieldErrorDto`.
- **Why**: not given. The order of the errors was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D4

### D6: Which limits now

- **Question**: Which field limits go into the contract in this change?
- **Decision**: Only the recipe's: name, description, number of ingredient lines, ingredient quantity and name, repeated category. The household name limit and the manual shopping item limits come with their DTOs in `be-households` and `be-shopping`.
- **Alternatives**: Every domain's limits now, without DTOs or validators.
- **Why**: not given
- **Depends on**: D1, D2, D4

### D7: Sign-in request

- **Question**: What does the app send to sign in?
- **Decision**: The provider (`GOOGLE` or `APPLE`), the provider's ID token and a nonce. Whether a name is stored, and the profile read, are decided in `be-auth`, which adds them to the contract if needed.
- **Alternatives**: The same plus a nullable name that the app fills on Apple's first sign-in; provider and ID token without a nonce.
- **Why**: not given. The nonce stops an ID token taken from another sign-in from being replayed, as the `be-auth` chunk already notes.
- **Depends on**: D1

### D8: Nonce form

- **Question**: In what form does the nonce travel?
- **Decision**: The app creates a raw nonce, gives the provider its hash, and sends the raw nonce in the sign-in request. The backend hashes the raw nonce and compares it with the ID token's nonce; when they differ, the response is 401 `INVALID_PROVIDER_TOKEN`. The same rule applies to Google and Apple.
- **Alternatives**: The same value given to the provider and sent to the backend, compared as is; leave the form to `be-auth` and `app-auth-ui`.
- **Why**: not given. Apple's recommended pattern; the raw nonce is seen only by the device and the Csuporka backend.
- **Depends on**: D7

### D9: Nonce hash

- **Question**: How do the app and the backend compute the nonce hash so that they get the same value?
- **Decision**: The spec defines it: the SHA-256 of the raw nonce's UTF-8 bytes, written as lowercase hexadecimal, with the test vector `abc` → `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`. Each side computes it with its own platform API and tests against the vector. The contract gets no new dependency.
- **Alternatives**: A `nonceHash(raw)` helper in the contract, built on a multiplatform hash library such as okio, which would also land on the backend's classpath.
- **Why**: not given
- **Depends on**: D8

### D10: Token response

- **Question**: What does a successful sign-in and a successful refresh return?
- **Decision**: Only the two tokens, `TokenPairDto(accessToken, refreshToken)`. The profile is a separate endpoint in `be-auth`.
- **Alternatives**: The tokens plus the access token's expiry, for refreshing ahead of time, which `specs/contract/api-auth-tokens` does not use; the tokens plus the user's and household's data.
- **Why**: not given. The app refreshes after a 401, so it does not need the expiry.
- **Depends on**: D1

### D11: Auth paths

- **Question**: What paths and methods do the auth endpoints have?
- **Decision**: `POST /api/auth/sign-in`, `POST /api/auth/refresh`, `POST /api/auth/logout`. Logout has no body and returns 204.
- **Alternatives**: `POST /api/auth/login`, `POST /api/auth/token`, `POST /api/auth/logout`.
- **Why**: not given. The same words as the specs.
- **Depends on**: D3

### D12: Validation of auth requests

- **Question**: Does the contract's validator check the sign-in and refresh requests?
- **Decision**: Only for empty values. An `idToken`, `nonce` or `refreshToken` that is `""` or only whitespace gets 400 `VALIDATION_FAILED` with a `REQUIRED` field error. There is no length limit; a wrong token fails verification and gets 401.
- **Alternatives**: No validator, so an empty token gets 401 `INVALID_PROVIDER_TOKEN` or `INVALID_REFRESH_TOKEN`; empty values plus upper length limits with `TOO_LONG`.
- **Why**: not given. `specs/contract/api-errors`, "Error precedence", puts `VALIDATION_FAILED` before the token errors, so an empty field gets the same error as elsewhere.
- **Depends on**: D4, D5, D7

### D13: Recipe endpoints

- **Question**: What do the recipe endpoints and their request type look like?
- **Decision**: `GET` and `POST /api/recipes`; `GET`, `PUT` and `DELETE /api/recipes/{recipeId}`. Create and update send the same `RecipeRequestDto` (name, description, ingredient lines, categories); the response is `RecipeDto`.
- **Alternatives**: The same paths with separate `CreateRecipeRequestDto` and `UpdateRecipeRequestDto` of identical content.
- **Why**: not given
- **Depends on**: D3

### D14: Recipe collection contents

- **Question**: What does the recipe collection response hold for each recipe?
- **Decision**: A summary, `RecipeSummaryDto`, with the UUID, name and categories. The whole recipe comes from `GET /api/recipes/{recipeId}`.
- **Alternatives**: Every field of every recipe.
- **Why**: not given. The collection and the assign screen show only these; a recipe can be about 70 KB.
- **Depends on**: D13

### D15: List shape

- **Question**: In what form is a list returned?
- **Decision**: Wrapped in an object, such as `RecipeListDto(recipes)`.
- **Alternatives**: A bare JSON array.
- **Why**: not given. Fields can be added later, and it matches the plan response, which must also carry today.
- **Depends on**: D14

### D16: Recipe collection order

- **Question**: In what order does the backend return the recipe collection?
- **Decision**: By name in Hungarian alphabetical order (ICU collation for Hungarian, so `á` sorts with `a` and `cs` after `c`). Recipes with the same name are ordered by created time, then by UUID.
- **Alternatives**: Newest first by created time; last updated first.
- **Why**: not given. Easiest to search. The tie-breakers were proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D14

### D17: Names

- **Question**: What are the new types and objects called?
- **Decision**: In `.auth`: `AuthProvider` (`GOOGLE`, `APPLE`), `SignInRequestDto`, `RefreshRequestDto`, `TokenPairDto`, `AuthPaths`. In `.recipe`: `RecipeRequestDto`, `IngredientLineDto`, `RecipeDto`, `RecipeSummaryDto`, `RecipeListDto`, `RecipePaths` with the `recipe(id)` helper, `RecipeLimits` and the validator `validateRecipe()`. Every area has its own `Paths` and `Limits` objects in its own package; later `be-*` chunks follow the pattern.
- **Alternatives**: The same DTO names with every path in one `ApiPaths` object.
- **Why**: not given. Follows `contract-serialization` D12 and D13.
- **Depends on**: D3, D4

### D18: Spec layout

- **Question**: Where do this change's rules go in the specs?
- **Decision**: A new spec `specs/contract/contract-validation` for the validators: what they check, what they return, and that both sides use them. The recipe collection order goes into `specs/contract/domain-recipe`, the nonce rule into `specs/contract/api-auth-tokens`. Paths, field names and types are defined by the code and not restated.
- **Alternatives**: New `api-recipes` and `api-auth` specs for endpoint behavior, plus `contract-validation`.
- **Why**: not given. Each rule goes where similar rules already live.
- **Depends on**: D4, D8, D16

### D19: Tests

- **Question**: What is tested in this change?
- **Decision**: An exact-JSON test for every new DTO (as in `contract-serialization` D15). Unit tests for the validators at every edge: empty and one character, the maximum and one over it, an emoji counted as two characters, whitespace only, a repeated category, 50 and 51 ingredient lines. A test for the path helper. Everything in `commonTest`, so it runs on the JVM in CI and on the iOS simulator locally.
- **Alternatives**: none offered; follows the settled test approach.
- **Why**: not given
- **Depends on**: D5, D12, D13, D17

### D20: Success status of sign-in and refresh

- **Question**: What HTTP status do a successful sign-in and a successful refresh get? `specs/contract/api-conventions` gives a create 201; a sign-in starts a session but creates no API item that can be read later.
- **Decision**: 200 for both, with the `TokenPairDto` in the body. The 201 rule for creates does not apply to them.
- **Alternatives**: 201 for sign-in, because it creates a session, and 200 for refresh.
- **Why**: not given. The usual form for token endpoints. Raised while writing design.md and answered by the user on 2026-12-19.
- **Depends on**: D10, D11

## Facts

- The recipe's limits: name 1–100 characters, description up to 5000, 0–50 ingredient lines, quantity 1–20, ingredient name 1–100, 0–6 distinct categories. — source: `openspec/specs/contract/domain-recipe/spec.md`, "Recipe fields", "Ingredient lines"
- Field error paths use dots and zero-based indexes, such as `ingredients[2].name`; a repeated category is reported at the second copy, such as `categories[1]`, with `DUPLICATE`; `REQUIRED` wins; only `TOO_SHORT`, `TOO_LONG` and `TOO_MANY` carry limits. — source: `openspec/specs/contract/api-errors/spec.md`
- Text length is `String.length`, emptiness is `String.isBlank()`, and text is stored as sent. — source: `openspec/specs/contract/api-conventions/spec.md`, "Text length is counted the same on both sides"
- Only sign-in and refresh are public; logout ends the session named by the access token and returns 204; sign-in and refresh return both tokens in the body. — source: `openspec/specs/contract/api-auth-tokens/spec.md`
- On sign-in and refresh, `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN` come after `VALIDATION_FAILED`. — source: `openspec/specs/contract/api-errors/spec.md`, "Error precedence"
- Updates replace the whole item, and the item is identified only by the path; create returns 201, update 200, delete 204; lists come whole in the order their feature spec defines. — source: `openspec/specs/contract/api-conventions/spec.md`
- The provider token check includes a nonce that the app creates for each sign-in and sends with the sign-in request. — source: `docs/breakdown/chunks/08-be-auth.md`, "Open questions for the deep-dive session"
- The SHA-256 of `abc` is `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`. — source: `printf 'abc' | shasum -a 256` on 2026-12-19
- The contract already has `ContractJson`, the date, time and UUID serializers, `ProblemDto`, `FieldErrorDto`, `ErrorCode`, `FieldErrorCode`, `Category` and `MeasurementUnit`, with sub-packages per area and the `Dto` suffix. — source: `contract/src/commonMain/`, `openspec/changes/archive/2026-12-19-contract-serialization/decisions.md` D12, D13
- Request and response types live in `contract/`; the backend's OpenAPI schema must be strict. — source: `backend/AGENTS.md` §4

## Out of scope

- The profile read endpoint, and whether a name (such as Apple's first-sign-in name) or an email is stored: `be-auth`.
- How the app creates the nonce (random source, length) and passes its hash to the provider SDKs: `app-auth-ui`.
- The DTOs, paths, limits and validators of the plan, shopping list, household, invite, notification preferences, device token and account deletion: the `be-*` chunk of each (`be-planner`, `be-shopping`, `be-households`, `be-notifications`), per D2.
- Variety chips (client or server) and shopping list regeneration: `be-planner` and `be-shopping`.
- Jackson settings for the new types and the Spring controllers that use the paths and validators: `be-common`, `be-auth`, `be-recipes`.
- Ktor calls using the paths and the token types: `app-api-client`, `app-auth-connect`, `app-recipes-connect`.
- Empty, loading and failed states, user-facing text and its language, Android and iOS differences: not applicable, this change adds no screen; the app chunks own them.
- Household ownership, dates and the data lifecycle: already settled by the domain specs; this change adds nothing to them.
- CI changes: not needed, the existing workflow already runs `jvmTest`.

## Deferred

None
