# Proposal

## Why

The contract has its serialization foundation and error model, but no endpoint yet. `be-auth`, `be-recipes`, `app-api-client` and the sign-in and recipe connect chunks need the sign-in, refresh, logout and recipe types and paths, and both sides need one shared check of the recipe's field limits so they cannot drift apart. These are the endpoints whose rules the specs already settle; the other domains' types come with the `be-*` chunk that builds each feature (D1, D2).

## What Changes

- Add the auth types in `.auth`: `AuthProvider` (`GOOGLE`, `APPLE`), `SignInRequestDto` (provider, ID token, nonce), `RefreshRequestDto`, `TokenPairDto` (access and refresh token only), and `AuthPaths` for `POST /api/auth/sign-in`, `/refresh` and `/logout`. Sign-in and refresh succeed with 200 (D7, D10, D11, D17, D20).
- Add the recipe types in `.recipe`: `RecipeRequestDto` for both create and update, `IngredientLineDto`, `RecipeDto`, `RecipeSummaryDto` (UUID, name, categories), `RecipeListDto`, and `RecipePaths` for `GET`/`POST /api/recipes` and `GET`/`PUT`/`DELETE /api/recipes/{recipeId}`, with a helper that fills in the UUID (D3, D13–D15, D17).
- Add `RecipeLimits` with the recipe's limits as constants, and validators for the recipe, sign-in and refresh requests that return the field errors of a 400 response, in a fixed order. The backend and the app both run them (D4–D6, D12).
- Define in the specs that the recipe collection is ordered by name in Hungarian alphabetical order (D16), and that a sign-in is bound to a nonce whose SHA-256 the provider token must carry (D8, D9).
- Add exact-JSON tests for every new type, edge tests for the validators and tests for the path helper (D19).
- Update `contract/AGENTS.md` and `contract/CLAUDE.md` with the rules for paths, limits and validators.
- Update the breakdown: the `contract` chunk now covers auth and recipes only, and `be-auth`, `be-planner`, `be-notifications`, `be-shopping` and `be-households` each add their own types to `contract/` (D2); `be-recipes` gets a note on the collection order and the shared validator.

Nothing breaks: the change adds types to the contract and requirements to the specs.

## Capabilities

### New Capabilities

- `contract/contract-validation`: the contract's shared validators: which requests they check, what they return, and that the backend and the app both use them.

### Modified Capabilities

- `contract/domain-recipe`: adds the order of the recipe collection.
- `contract/api-auth-tokens`: adds the nonce that binds a provider token to its sign-in, and the 200 status of sign-in and refresh.

## Shared Specs

This change adds:
- `specs/contract/contract-validation` (new), every requirement.
- `specs/contract/domain-recipe`, "The recipe collection is ordered by name".
- `specs/contract/api-auth-tokens`, "Sign-in and refresh answer 200" and "Sign-in is bound to a nonce".

It implements, as contract types, constants and validators:
- `specs/contract/domain-recipe`: "Recipe fields", "Categories are a fixed set" (no repeated category) and "Ingredient lines" (the limits).
- `specs/contract/domain-household`: "Field rules are checked on both sides" (the shared check).
- `specs/contract/api-errors`: "Field errors name the field", "One field error per field" and "Field error codes".
- `specs/contract/api-conventions`: "Endpoints share a base path", "Field names follow the contract", "Text length is counted the same on both sides" and "Updates replace the whole item" (one request type for create and update).
- `specs/contract/api-auth-tokens`: "Only sign-in and refresh are public" (the paths) and "Refresh tokens travel in the body".

It depends on:
- `specs/contract/contract-serialization`: every requirement, for the new types.
- `specs/contract/api-errors`: "Error precedence" and "Request error codes".
- `specs/contract/api-conventions`: "Documented fields are always present", "Success responses" and "Lists are returned whole".
- `specs/contract/contract-build`: "The contract's public surface is explicit" and "Contract changes are checked automatically".

## Impact

- **New code**: `contract/src/commonMain` packages `.auth` and `.recipe`, and their tests in `contract/src/commonTest`.
- **Changed files**: `contract/AGENTS.md`, `contract/CLAUDE.md`, `docs/breakdown/chunks/01-contract.md`, and the chunk files of `be-auth`, `be-recipes`, `be-planner`, `be-notifications`, `be-shopping` and `be-households`.
- **Dependencies**: none new.
- **Other builds**: unchanged. `be-auth` and `be-recipes` use the paths and validators in their controllers; `app-api-client` and the connect chunks call the endpoints with these types.
- **CI**: unchanged; the new tests run in `jvmTest`.
