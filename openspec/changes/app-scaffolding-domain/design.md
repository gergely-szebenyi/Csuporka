# Design

## Context

After `app-scaffolding-shell`, `:shared` holds:

- the packages `.app`, `.config`, `.planner`, `.shopping` and `.profile`;
- the generated `Res` class in `.resources`;
- three strings in `composeResources/values/strings.xml`.

It has no domain code. `commonTest` holds `KoinModulesTest` and the navigation UI tests. It is compiled into the Android host test run and into the Android device test run. The Gradle filter skips `*UiTest` classes in the host run.

Relevant facts:

- **Contract**: `:shared` already depends on the contract in `commonMain`, which provides:
  - `validateRecipe(RecipeRequestDto): List<FieldErrorDto>`;
  - `RecipeRequestDto` and `IngredientLineDto`;
  - the enums `Category`, `MeasurementUnit`, `FieldErrorCode` and `ErrorCode`.

  The contract uses `kotlin.uuid.Uuid` without an opt-in, so `Uuid` needs none in `:shared` either.
- **Catalog**: the shared catalog already has `assertk` (0.28.1) and `kotlinx-datetime` (0.9.0). kotlinx-datetime reaches `:shared` today only through the contract's `api` dependency.
- **Warnings**: `:shared` compiles with `allWarningsAsErrors`.

See `proposal.md` for the motivation and `specs/mobile/app-recipes` for the requirements.

## Goals / Non-Goals

**Goals:**
- The UI chunks can be written against `.domain` alone, and only `.domain.recipe` and `.domain.result` touch the contract.
- The recipe check cannot drift from the backend's check: it runs the contract's validator, and only converts its input and output.
- When the contract adds a category, unit or field error code, `:shared` stops compiling until the app's enum and mapping follow.

**Non-Goals:**
- Mapping DTOs onto the models, or HTTP errors onto `DataError`. The connect chunks and `app-api-client` do that. Only the conversions the recipe check needs are written here.
- Koin bindings. Nothing in `.domain` is injected; the domain code is plain types and functions.
- Any screen. The labels are added, but nothing shows them yet.

## Decisions

### Packages and files (D13)

```
com.prekogdevs.csuporka.mobile.domain
├── result     Result.kt (Result, EmptyResult, helpers), DomainError.kt, DataError.kt,
│              FieldError.kt (FieldError, FieldErrorCode), FieldErrorMapping.kt
├── user       UserId.kt, User.kt
├── household  HouseholdId.kt, Household.kt
├── recipe     RecipeId.kt, Recipe.kt (Recipe, IngredientLine), RecipeSummary.kt, RecipeDraft.kt,
│              Category.kt, MeasurementUnit.kt, RecipeMapping.kt, RecipeValidation.kt, RecipeLabels.kt
├── plan       PlanEntryId.kt, PlanEntry.kt
└── shopping   ShoppingItemId.kt, ShoppingList.kt (ShoppingList, ShoppingItem)
```

Each ID's value class sits in its area's package, next to its model.

Only `FieldErrorMapping.kt`, `RecipeMapping.kt` and `RecipeValidation.kt` import contract types. The contract's `Category`, `MeasurementUnit` and `FieldErrorCode` have the same simple names as the app's, so those files import them under aliases (`ContractCategory`, `ContractMeasurementUnit`, `ContractFieldErrorCode`).

### Result (D4, D5)

```kotlin
interface DomainError

sealed interface Result<out D, out E : DomainError> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E : DomainError>(val error: E) : Result<Nothing, E>
}

typealias EmptyResult<E> = Result<Unit, E>
```

`map`, `onSuccess`, `onFailure` and `asEmptyResult` are extensions in the same file, with the signatures of `kmp-error-handling` and `DomainError` in place of `Error`. The three that take a lambda are `inline`; `asEmptyResult` takes none, and an `inline` there would only add a warning, which the build treats as an error. They return a `Result`, so calls can be chained.

How the name `Result` resolves:

- Inside `.domain.result`, the package's own `Result` takes precedence over the default import `kotlin.Result`.
- Every other file imports `com.prekogdevs.csuporka.mobile.domain.result.Result` explicitly, which also hides `kotlin.Result`.

### DataError (D6)

A `sealed interface DataError : DomainError`. Every case is a `data object`, except `data class Validation(val fieldErrors: List<FieldError>)`.

The KDoc of each case names the contract codes and failures that map onto it. `app-api-client` writes the mapping from that list:

| Case | Contract code or failure |
|---|---|
| `NoConnection` | no network, host unreachable |
| `Timeout` | the request timed out |
| `Unauthenticated` | `UNAUTHENTICATED`, `INVALID_REFRESH_TOKEN` |
| `SignInRejected` | `INVALID_PROVIDER_TOKEN` |
| `NotFound` | `NOT_FOUND` |
| `DayAlreadyPlanned` | `DAY_ALREADY_PLANNED` |
| `PastDayReadOnly` | `PAST_DAY_READ_ONLY` |
| `LimitReached` | `LIMIT_REACHED` |
| `Conflict` | `CONFLICT` |
| `Validation` | `VALIDATION_FAILED`, and a failed recipe check (D8) |
| `Server` | `INTERNAL_ERROR`, any 5xx |
| `Unexpected` | `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE`, `ROUTE_NOT_FOUND`, a response the app cannot read |

All 13 contract codes appear in the table.

### FieldError (D7)

- `data class FieldError(val field: String, val code: FieldErrorCode, val min: Int?, val max: Int?)`.
- `enum class FieldErrorCode` with the contract's seven constants, in the contract's order.
- `FieldErrorMapping.kt` holds `internal fun FieldErrorDto.toDomain(): FieldError`. The code mapping is an exhaustive `when` over the contract's enum, with no `else` branch. `app-api-client` reuses it for the field errors of a 400 response.

### IDs (D10)

`@JvmInline value class RecipeId(val value: Uuid)`, and the same for `UserId`, `HouseholdId`, `PlanEntryId` and `ShoppingItemId`.

### Models (D2, D11, D12)

```kotlin
data class User(val id: UserId, val householdId: HouseholdId)

sealed interface Household {
    val id: HouseholdId
    data class Personal(override val id: HouseholdId) : Household
    data class Shared(override val id: HouseholdId, val name: String) : Household
}

data class Recipe(
    val id: RecipeId,
    val name: String,
    val description: String,          // "" when there is none
    val ingredients: List<IngredientLine>,
    val categories: Set<Category>,
)
data class IngredientLine(val quantity: String, val unit: MeasurementUnit, val name: String)
data class RecipeSummary(val id: RecipeId, val name: String, val categories: Set<Category>)
data class RecipeDraft(
    val name: String,
    val description: String,
    val ingredients: List<IngredientLine>,
    val categories: Set<Category>,
)

data class PlanEntry(val id: PlanEntryId, val date: LocalDate, val recipe: RecipeSummary)

data class ShoppingList(val items: List<ShoppingItem>)
sealed interface ShoppingItem {
    val id: ShoppingItemId
    val checked: Boolean
    data class FromRecipe(override val id: ShoppingItemId, override val checked: Boolean, val recipeId: RecipeId) : ShoppingItem
    data class Manual(override val id: ShoppingItemId, override val checked: Boolean, val text: String) : ShoppingItem
}
```

The KDoc of each model names the `domain-*` spec it follows.

The models check nothing when they are built: no `init` blocks and no `require`. The field rules are checked once, by the contract's validator, through the recipe check.

**Category order (D12).** Kotlin enums compare by declaration order, so `categories.sorted()` gives Főzelék, Hús, Hal, Rizs, Krumpli, Tészta. The recipe check uses it to build the request. The UI chunks use it to show the categories. No extra helper is added.

### Enums and their mapping (D3)

- `enum class Category` and `enum class MeasurementUnit` copy the contract's constants in the same order. Their KDoc points to the contract enum, and says that the two must change together.
- `RecipeMapping.kt` holds the conversions, all `internal`. Each is an exhaustive `when` with no `else` branch, so a constant added on either side breaks the build:
  - `Category.toContract()` and `ContractCategory.toDomain()`;
  - `MeasurementUnit.toContract()` and `ContractMeasurementUnit.toDomain()`;
  - `IngredientLine.toContract()`;
  - `RecipeDraft.toRequestDto()`.

  The connect chunks reuse them.
- `RecipeDraft.toRequestDto()` copies name, description and ingredient lines unchanged, and builds the categories list from `categories.sorted()`.

### Recipe check (D8)

```kotlin
fun RecipeDraft.validate(): EmptyResult<DataError.Validation> {
    val errors = validateRecipe(toRequestDto()).map { it.toDomain() }
    return if (errors.isEmpty()) Result.Success(Unit) else Result.Error(DataError.Validation(errors))
}
```

The check does not trim, reorder or drop anything. The field errors are the contract's, one for one: same paths, codes, limits and order.

When a recipe is edited, its ID is not part of the draft (D9). The edit flow passes the ID next to the draft. The check does not need it.

### Labels (D14)

Seventeen strings go into the existing `composeResources/values/strings.xml`. Each key is the prefix plus the enum constant in lower case:

| Key | Text |
|---|---|
| `category_vegetable_stew` | Főzelék |
| `category_meat` | Hús |
| `category_fish` | Hal |
| `category_rice` | Rizs |
| `category_potato` | Krumpli |
| `category_pasta` | Tészta |
| `unit_gram` | g |
| `unit_decagram` | dkg |
| `unit_kilogram` | kg |
| `unit_milliliter` | ml |
| `unit_deciliter` | dl |
| `unit_liter` | l |
| `unit_piece` | db |
| `unit_tablespoon` | ek |
| `unit_teaspoon` | tk |
| `unit_coffee_spoon` | kk |
| `unit_pinch` | csipet |

`RecipeLabels.kt` holds `val Category.label: StringResource` and `val MeasurementUnit.label: StringResource`. Each is an exhaustive `when` that returns `Res.string.category_*` or `Res.string.unit_*`. The UI calls `stringResource(category.label)`.

### Dependencies (D15) and the host test filter (D17)

In `mobile/shared/build.gradle.kts`:

- `implementation(libs.kotlinx.datetime)` in `commonMain.dependencies`;
- `implementation(libs.assertk)` in `commonTest.dependencies`;
- `excludeTestsMatching("*ResourceTest")` in the `Test` task filter, next to `*UiTest`.

The catalog does not change.

### Tests (D16)

All test classes live in `commonTest`, in the package of the code they test. None is named `*UiTest`. All but the labels test run in `:shared:testAndroidHostTest`, in `:shared:iosSimulatorArm64Test` and in the device test run. The labels test reads Compose resources, which the host run cannot, so it is named `*ResourceTest`, and the host filter skips that pattern next to `*UiTest` (D17).

- **`domain/result/ResultTest`**:
  - `map` transforms a `Success` and passes an `Error` through unchanged;
  - `onSuccess` runs only for a `Success`, and `onFailure` only for an `Error`, and both return the same result;
  - `asEmptyResult` turns `Success(x)` into `Success(Unit)` and keeps the `Error`.
- **`domain/recipe/RecipeMappingTest`**:
  - the app's and the contract's constant names are equal and in the same order, for both enums;
  - every constant maps to the contract and back to itself, in both directions;
  - `toRequestDto()` lists the categories in enum order: a draft built with Tészta and then Főzelék gives `[VEGETABLE_STEW, PASTA]`.
- **`domain/recipe/RecipeValidationTest`**, covering the scenarios of `specs/mobile/app-recipes`, "The app's recipe check gives the backend's field errors" and "A recipe holds each category once":
  - a recipe at every limit, and a recipe with only a name, pass;
  - a name of 101 characters fails with `TOO_LONG` and the maximum 100;
  - an empty name fails with `REQUIRED`;
  - the several-fields case fails with its three errors in order;
  - a set built with Hús twice holds one Hús, and the check reports no `DUPLICATE`;
  - for each invalid draft above, the check's errors equal `validateRecipe(draft.toRequestDto())` converted field by field. This shows the check adds and drops nothing.
- **`domain/recipe/RecipeLabelsResourceTest`**: reads every category's and every unit's label with `getString` and compares the texts to the lists in the spec, in enum order. This covers "every key has a label" and the exact Hungarian texts.

## Risks / Trade-offs

- **`Result` hides `kotlin.Result`.** A file that forgets the import, outside `.domain.result`, silently gets `kotlin.Result`. → The `Result.Success` and `Result.Error` cases do not exist on `kotlin.Result`, so such a file fails to compile as soon as it touches them. Code review catches the rest.
- **Two copies of each enum.** The app's `Category` and `MeasurementUnit` repeat the contract's. → The exhaustive `when` mappings break the build on any added constant. The name-and-order test catches a reorder or a rename that the compiler cannot.
- **Compose resources in the Android host test.** `getString` cannot read the resources in `testAndroidHostTest` ("Method getSystem in android.content.res.Resources not mocked"); task 4.2 showed it. → The labels test is a `*ResourceTest` and runs only on a device or emulator and on the iOS simulator (D17). On a machine without a running emulator, `./gradlew build` therefore does not read the Android labels; CI does.
- **`.domain` depends on Compose resources.** The labels sit next to the enums (D14), so `.domain.recipe` imports `StringResource` and `Res`. This is accepted: `:shared` is one module, and the UI is the only user of the labels.

## Migration Plan

Not applicable. The app has not been released, and nothing stored or sent changes.
