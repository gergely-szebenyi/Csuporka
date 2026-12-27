# Proposal

## Why

The UI chunks need shared domain models, a typed result and the app-wide error type. Without them, each chunk would define its own, or depend on the contract, which the breakdown rules out (2026-12-17). `app-api-client` also needs an error type to map the contract's errors onto. This is the third and last change of `app-scaffolding` (`app-scaffolding-build` D1).

## What Changes

- Add the app's own sealed `Result<D, E>` with `Success` and `Error`, the alias `EmptyResult<E>`, and the helpers `map`, `onSuccess`, `onFailure` and `asEmptyResult` (D4). The error type is bounded by the marker interface `DomainError` (D5).
- Add the sealed `DataError`. It covers both connection failures and every contract error code, grouped into these cases (D6):
  - `NoConnection`, `Timeout`;
  - `Unauthenticated`, `SignInRejected`;
  - `NotFound`, `DayAlreadyPlanned`, `PastDayReadOnly`, `LimitReached`, `Conflict`;
  - `Validation(fieldErrors)`, `Server`, `Unexpected`.
- Add the app's own `FieldError` (path, code, min, max) and `FieldErrorCode` enum, in the contract's shape (D7).
- Add the core domain models, holding only the fields of the `domain-*` specs (D2, D11). There are no timestamps:
  - `User`;
  - `Household`, either `Personal` or `Shared`;
  - `Recipe` with `IngredientLine`, and `RecipeSummary`;
  - `PlanEntry` with a `LocalDate` and a `RecipeSummary`;
  - `ShoppingList` with `ShoppingItem`, either `FromRecipe` or `Manual`.
- Add one value class around `Uuid` per entity: `UserId`, `HouseholdId`, `RecipeId`, `PlanEntryId`, `ShoppingItemId` (D10).
- Add the app's own `Category` and `MeasurementUnit` enums, with the contract's keys in the contract's order. Each has a mapping to the contract's enum and back (D3). A recipe holds its categories as a set, in the enum's order (D12).
- Add `RecipeDraft`, a recipe without an ID (D9), and the recipe check. The check runs the contract's `validateRecipe` on the draft and returns `EmptyResult<DataError.Validation>` (D8).
- Add 17 Hungarian string resources, `category_*` and `unit_*`, and a `label` mapping for each enum (D14).
- Put the code in `.domain.result`, `.domain.user`, `.domain.household`, `.domain.recipe`, `.domain.plan` and `.domain.shopping` (D13).
- Add AssertK to `:shared` `commonTest`, and kotlinx-datetime as a direct `commonMain` dependency (D15). Both are already in the shared catalog.
- Add unit tests in `commonTest` for the `Result` helpers, the recipe check, the enum mappings and the labels. They run on the Android host and on the iOS simulator (D16), except the labels test, which reads string resources and runs on an emulator and the iOS simulator (D17).
- Update `mobile/AGENTS.md`, the `app-scaffolding` chunk and `OVERVIEW.md` to the new state.

Nothing is breaking. The app has not been released, and `contract/` does not change.

## Capabilities

### New Capabilities

- `mobile/app-recipes`: how the app presents and checks a recipe. It covers the Hungarian labels of the categories and units, the order the categories appear in, and the check a recipe passes before the app sends it. `app-recipes-ui` will extend it with the recipe screens.

### Modified Capabilities

None. The `Result` and error types and the models are internal: they change no behavior a user or the backend can observe, so they are described in design, not in a spec.

## Shared Specs

This change adds no `specs/contract/` requirement and changes none.

It implements the app's part of these requirements, for recipes:

- `specs/contract/contract-validation`, "Both sides check requests with the contract's validators": the app checks a recipe with the contract's validator and no other way. The app's use of the sign-in and refresh validators is not part of this change.
- `specs/contract/domain-household`, "Field rules are checked on both sides": the check gives the recipe form what it needs to block a recipe that breaks a field rule. `app-recipes-ui` does the blocking.
- `specs/contract/domain-recipe`, "Categories are a fixed set" and "Ingredient lines": "Clients show a label for each key".

It depends on these requirements:

- `specs/contract/contract-validation`:
  - "The recipe validator checks every recipe field rule";
  - "Field errors come in a fixed order";
  - "A valid request has no field errors".
- `specs/contract/api-errors`:
  - "Field errors name the field";
  - "Field error codes";
  - "Request error codes";
  - "Authentication error codes";
  - "Not-found error codes";
  - "Conflict error codes";
  - "Internal errors reveal no details".

  `DataError` and `FieldError` have one case or constant for each of these codes.
- `specs/contract/api-conventions`, "Fixed-list keys are the same on both sides": the app's enums keep the contract's keys.
- The models follow these requirements:
  - `specs/contract/domain-user`, "Every user belongs to exactly one household";
  - `specs/contract/domain-household`, "Only shared households have a name";
  - `specs/contract/domain-recipe`, "Recipe fields";
  - `specs/contract/domain-plan`, "Plan entries";
  - `specs/contract/domain-shopping-list`, "Shopping list items" and "Manual items".

## Impact

- **Code**: the new package `com.prekogdevs.csuporka.mobile.domain` in `mobile/shared/src/commonMain/`, with its tests in `commonTest`. No screen changes.
- **Resources**: `mobile/shared/src/commonMain/composeResources/values/strings.xml` gains 17 strings.
- **Build**: `mobile/shared/build.gradle.kts` gains AssertK and kotlinx-datetime, and its host test filter also skips `*ResourceTest` (D17). The shared catalog does not change.
- **CI**: no change. The new tests run in the existing host and iOS simulator steps.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/chunks/03-app-scaffolding.md`, `docs/breakdown/OVERVIEW.md`.
