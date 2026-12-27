# Decisions: app-scaffolding-domain

Chunk: app-scaffolding
Confirmed by the user on 2026-12-27.

## Summary

This change is the third and last of the `app-scaffolding` chunk. It gives the app its own typed `Result`, the app-wide error type that `app-api-client` will map the contract's errors onto, and the core domain models (user, household, recipe, plan, shopping list) with the fields the domain specs define. It also adds a recipe check that runs the contract's validator on the app's own recipe draft, and the Hungarian labels of the recipe categories and units. The models are the app's own types, so the UI chunks build on them without using the contract.

## Decisions

### D1: Name and content of the change

- **Question**: What is this change called, and what does it contain?
- **Decision**: `app-scaffolding-domain`. It contains the `Result` and error types, the domain models, the recipe check and the category and unit labels.
- **Alternatives**: none offered; the name follows `app-scaffolding-build` and `app-scaffolding-shell`.
- **Why**: not given. The name was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: none

### D2: How complete the models are

- **Question**: How detailed are the app's domain models now?
- **Decision**: They hold only the fields that the specs in `openspec/specs/contract/domain-*` define. A field that a screen needs on top of these, such as the user's name on the Profil tab, is added by that screen's UI chunk.
- **Alternatives**: Complete models now, with every field the Figma screens show (name, email, member list); only the recipe now, the other models with their UI chunks.
- **Why**: not given
- **Depends on**: none

### D3: Categories and units

- **Question**: Does the app model use the contract's `Category` and `MeasurementUnit`, or its own enums?
- **Decision**: The app gets its own `Category` (6 constants) and `MeasurementUnit` (11 constants) enums, with the same keys in the same order as the contract's. An exhaustive `when` maps them onto the contract's enums and back; the connect chunks use the same mapping. A test checks that the two lists match.
- **Alternatives**: The domain models use the contract's enums directly, which makes UI code depend on the contract.
- **Why**: not given. It keeps the breakdown's decision of 2026-12-17 that UI chunks do not depend on `contract`.
- **Depends on**: none

### D4: Result type

- **Question**: What type does the app use for operations that succeed or fail, such as repository calls and validation?
- **Decision**: Its own sealed `Result<D, E>` with the cases `Success` and `Error`, the alias `EmptyResult<E>` for `Result<Unit, E>`, and the helpers `map`, `onSuccess`, `onFailure` and `asEmptyResult`. The type is named `Result`, like in the `kmp-error-handling` skill; importing it from its own package hides `kotlin.Result`.
- **Alternatives**: `kotlin.Result`, whose error can only be a `Throwable`; Arrow's `Either`, a new library. For the name: `Outcome`, `AppResult`.
- **Why**: not given
- **Depends on**: none

### D5: Marker interface for errors

- **Question**: What is the common supertype of the app's error types called?
- **Decision**: `DomainError`. `Result`'s error type parameter is bounded by it (`E : DomainError`).
- **Alternatives**: `Error`, as in the skill.
- **Why**: `Error` is already taken by `kotlin.Error`. Proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D4

### D6: App-wide error type

- **Question**: How much does the app-wide error type cover?
- **Decision**: One sealed type `DataError : DomainError` covering every error code of the contract and the connection failures:
  - connection: `NoConnection`, `Timeout`;
  - session and sign-in: `Unauthenticated` (for `UNAUTHENTICATED` and `INVALID_REFRESH_TOKEN`) and `SignInRejected` (for `INVALID_PROVIDER_TOKEN`);
  - feature codes: `NotFound`, `DayAlreadyPlanned`, `PastDayReadOnly`, `LimitReached`, `Conflict`;
  - `Validation(fieldErrors)`, for `VALIDATION_FAILED` and for the app's own recipe check (D8);
  - `Server`, for `INTERNAL_ERROR` and 5xx responses;
  - `Unexpected`, for the developer errors `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE` and `ROUTE_NOT_FOUND`, and for a response the app cannot read.

  `app-api-client` writes the mapping from the contract's errors.
- **Alternatives**: Only the errors every feature meets here, with feature-specific errors such as `DAY_ALREADY_PLANNED` added by their UI chunks; an enum of HTTP statuses, as in the skill, which cannot tell `DAY_ALREADY_PLANNED` from `LIMIT_REACHED` (both 409).
- **Why**: not given. The full list was the user's choice; the case names and the grouping of the codes were proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D5

### D7: Field errors

- **Question**: In what form does the app hold field errors, from its own check and from a 400 `VALIDATION_FAILED` response?
- **Decision**: Its own `FieldError` with the contract's structure: the field's path as text (such as `ingredients[2].name`), a code, a minimum and a maximum. The codes are the app's own `FieldErrorCode` enum with the contract's seven constants.
- **Alternatives**: Typed fields instead of paths, such as `RecipeField.Name` or `RecipeField.IngredientName(index)`.
- **Why**: not given
- **Depends on**: D6

### D8: Where the app runs the contract's recipe validator

- **Question**: The spec `openspec/specs/contract/contract-validation` requires the app to check a recipe with the contract's validator and no second way. Where does the app call it, when UI code does not use the contract?
- **Decision**: In this change, in `.domain.recipe`. The check turns the recipe draft (D9) into a `RecipeRequestDto`, calls the contract's `validateRecipe`, and returns `EmptyResult<DataError.Validation>`: success, or the same validation case that a 400 response gives, holding the app's `FieldError`s. The recipe form handles a local and a server-side validation error the same way.
- **Alternatives**: `app-recipes-ui` calls the validator itself, which makes that UI chunk depend on the contract. For the result: a list of field errors, empty when the recipe is valid, as the contract returns.
- **Why**: not given
- **Depends on**: D6, D7, D9

### D9: Recipe draft

- **Question**: What type does the recipe form work on when a recipe is created or edited, and what does the check receive?
- **Decision**: `RecipeDraft`, without an ID: name, description, ingredient lines and categories, like the contract's `RecipeRequestDto`. When a recipe is edited, its ID is a separate parameter.
- **Alternatives**: The full `Recipe`, with a nullable or temporary ID for a new recipe.
- **Why**: not given. The name was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D11

### D10: Identifiers

- **Question**: How are the identifiers typed?
- **Decision**: One value class around `kotlin.uuid.Uuid` per entity: `UserId`, `HouseholdId`, `RecipeId`, `PlanEntryId`, `ShoppingItemId`.
- **Alternatives**: `Uuid` everywhere, as in the contract; `String`.
- **Why**: not given. The compiler keeps them apart, at no run-time cost.
- **Depends on**: none

### D11: The models

- **Question**: What does each model hold?
- **Decision**:
  - `User(id, householdId)`. The sign-in provider and its user ID stay on the backend.
  - `Household`, a sealed type: `Personal(id)` and `Shared(id, name)`, where the name is required.
  - `Recipe(id, name, description, ingredients, categories)`, with `IngredientLine(quantity, unit, name)`; `description` is `""` when there is none.
  - `RecipeSummary(id, name, categories)`, the shape the contract already uses for the collection.
  - `PlanEntry(id, date, recipe)`, where `date` is a `LocalDate` and `recipe` a `RecipeSummary`, so the planner can show the name and the categories from one response. Whether the backend sends it that way is settled in `be-planner`.
  - `ShoppingList(items)`, with the sealed `ShoppingItem`: `FromRecipe(id, checked, recipeId)` and `Manual(id, checked, text)`. What a recipe item shows is added by `be-shopping` and `app-shopping-ui`.
  - No model holds created or updated times.
- **Alternatives**: User with only its ID, or with the provider too; household with a nullable name; plan entry with only the recipe ID; shopping item with an ingredient line and the recipe name now, or no shopping list model yet; models with `createdAt` and `updatedAt`.
- **Why**: not given
- **Depends on**: D2, D10, D12

### D12: Categories as a set

- **Question**: Which collection holds a recipe's categories?
- **Decision**: A `Set<Category>`, so the app cannot send a category twice. Screens show the categories in the enum's order, which is the order in Figma (Főzelék, Hús, Hal, Rizs, Krumpli, Tészta), and they go into the contract request in the same order.
- **Alternatives**: A `List`, as in the contract, with duplicates reported by the validator.
- **Why**: not given. The order was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D3

### D13: Packages

- **Question**: Where do the shared domain models and the `Result` and error types live?
- **Decision**: In a central `.domain` package with one sub-package per area: `.domain.result` (`Result`, `DomainError`, `DataError`, `FieldError`), `.domain.user`, `.domain.household`, `.domain.recipe`, `.domain.plan`, `.domain.shopping`.
- **Alternatives**: In the feature packages (`.recipe`, `.planner`, `.shopping`, `.profile`) with `Result` in `.common`; one flat `.core` package.
- **Why**: not given. Several features use the same models.
- **Depends on**: none

### D14: Category and unit labels

- **Question**: When do the Hungarian labels of the categories and units become string resources, and what are they?
- **Decision**: In this change, as 17 string resources in `composeResources/values/`, with the keys `category_*` and `unit_*` and a `label` mapping next to each enum in `.domain.recipe`.
  - Categories, from Figma: Főzelék, Hús, Hal, Rizs, Krumpli, Tészta.
  - Units, from `openspec/specs/contract/domain-recipe`: g, dkg, kg, ml, dl, l, db, ek, tk, kk, csipet.
- **Alternatives**: In `app-design-system`, with the chips; in the first UI chunk that shows a category or a unit.
- **Why**: not given. The planner's variety chips and the recipes both use them. The keys and the place of the mapping were proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D3, D13

### D15: Dependencies

- **Question**: Which libraries does this change add to `:shared`?
- **Decision**: AssertK, from the shared catalog (0.28.1), in `commonTest`; kotlinx-datetime, from the shared catalog, as a direct `commonMain` dependency, because `PlanEntry` uses `LocalDate`. It already reaches `:shared` through the contract.
- **Alternatives**: For assertions, only `kotlin.test`. For kotlinx-datetime, relying on the contract's dependency.
- **Why**: not given. AssertK is what the backend and the testing skills use. The direct kotlinx-datetime dependency was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D11

### D16: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Unit tests in `commonTest`, run on the Android host and on the iOS simulator:
  - the `Result` helpers;
  - that the app's recipe check returns what the contract's validator returns (the limits, the order of the errors, an empty name);
  - the mapping of both enums to the contract's and back;
  - that every category and unit key has a label.
- **Alternatives**: none offered
- **Why**: not given. Proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D3, D8, D14, D15

### D17: Where the labels test runs

- **Question**: The Android host run cannot read Compose string resources: `getString` fails there with "Method getSystem in android.content.res.Resources not mocked", and building a resource environment by hand needs the Compose plugin's internal API. Where does the labels test run?
- **Decision**: The test is named `RecipeLabelsResourceTest`. The host test filter in `mobile/shared/build.gradle.kts` skips `*ResourceTest` next to `*UiTest`, so a test that reads Compose resources runs on a device or emulator and on the iOS simulator. CI runs both.
- **Alternatives**: Naming it `*UiTest`, which needs no build change but says the test renders UI; checking only the resource keys on the host, with a separate `*UiTest` for the texts; Robolectric, a new library that `kmp-ui-testing` rules out.
- **Why**: not given. Proposed by the agent and chosen by the user during the implementation, 2026-12-27. It replaces the plan in design ("Tests") that every new test runs on the host as well.
- **Depends on**: D14, D16

## Facts

- Today and the planning window come from the backend, never from the device clock. Source: `docs/breakdown/chunks/13-app-planner-ui.md`, "In scope", and `openspec/specs/contract/api-conventions`, "The backend's clock decides today".
- The contract's error codes are `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE`, `UNAUTHENTICATED`, `INVALID_PROVIDER_TOKEN`, `INVALID_REFRESH_TOKEN`, `NOT_FOUND`, `ROUTE_NOT_FOUND`, `DAY_ALREADY_PLANNED`, `PAST_DAY_READ_ONLY`, `LIMIT_REACHED`, `CONFLICT`, `INTERNAL_ERROR`. Source: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/error/ErrorCode.kt`.
- The field error codes are `REQUIRED`, `TOO_SHORT`, `TOO_LONG`, `TOO_MANY`, `DUPLICATE`, `INVALID_VALUE`, `OUT_OF_RANGE`. Source: `.../contract/error/FieldErrorCode.kt`.
- The contract's recipe validator is `validateRecipe(RecipeRequestDto): List<FieldErrorDto>`, and `RecipeRequestDto` holds name, description, ingredient lines and a list of categories. Source: `.../contract/recipe/RecipeValidation.kt`, `RecipeRequestDto.kt`.
- `RecipeSummaryDto` holds ID, name and categories. Source: `.../contract/recipe/RecipeSummaryDto.kt`.
- The contract uses `kotlin.uuid.Uuid` for IDs and exposes kotlinx-datetime as an `api` dependency. Source: `.../contract/recipe/RecipeDto.kt`, `contract/build.gradle.kts`.
- The contract holds only the recipe's limits; the household name limit and the manual shopping item limits come with their DTOs in `be-households` and `be-shopping`. Source: `openspec/changes/archive/2026-12-19-contract-auth-recipe-api/decisions.md`, D6.
- Figma shows the categories as Főzelék, Hús, Hal, Rizs, Krumpli, Tészta, in this order, on the recipe form (node `28:889`) and in the planner's variety block (node `23:311`). Figma has no unit picker; the form shows the units `g` and `db`. Source: Figma file `ZB9EzZ2wRAPHZXDgsdxIOK`, pages `4 · Receptek` and `2 · Tervező`.
- AssertK 0.28.1 is in the shared catalog. Source: `gradle/libs.versions.toml`.

## Out of scope

- User-facing error messages and the `UiText` type: the first UI chunk that shows an error.
- Mapping the contract's error responses onto `DataError`: `app-api-client`.
- Mapping the contract's DTOs onto the models: the `app-*-connect` chunks.
- Checking the household name and the manual shopping item text: their limits are not in the contract yet; `be-households` and `be-shopping` add them, the UI chunks use them.
- Household members, the user's name and email, what a recipe item on the shopping list shows: their UI chunks (`app-household-ui`, `app-shopping-ui`) and backend chunks.
- Category icons: `app-design-system`.
- Screens, empty, loading and failed states, Android and iOS differences: not applicable, this change adds no screen.
- Changes to `contract/`: none.

## Deferred

None
