# Design

## Context

`contract/` has `ContractJson`, the serializers for `Instant`, `LocalDate`, `LocalTime` and `Uuid` in `.json`, the error model in `.error` (`ProblemDto`, `FieldErrorDto(field, code, min, max)`, `ErrorCode`, `FieldErrorCode`) and `Category` and `MeasurementUnit` in `.recipe`. The code rules in `contract/AGENTS.md` §4 apply unchanged: `Dto` suffix, no default values, enum name as wire key, explicit serializers for dates and UUIDs, an exact-JSON test per type. See proposal.md for why this change comes now.

## Goals / Non-Goals

**Goals:**
- The types, paths, limits and validators that `be-auth`, `be-recipes`, `app-api-client` and the sign-in and recipe connect chunks compile against.
- One implementation of the recipe, sign-in and refresh field checks, used by both sides.

**Non-Goals:**
- No Spring or Ktor code, no Jackson settings, no SHA-256 implementation in the contract (D9).
- No limits or validators for other domains (D6).

## Decisions

### Types (D7, D10, D13–D15, D17)

`.auth`:
- `AuthProvider { GOOGLE, APPLE }`
- `SignInRequestDto(provider: AuthProvider, idToken: String, nonce: String)`
- `RefreshRequestDto(refreshToken: String)`
- `TokenPairDto(accessToken: String, refreshToken: String)`

`.recipe`:
- `IngredientLineDto(quantity: String, unit: MeasurementUnit, name: String)`
- `RecipeRequestDto(name: String, description: String, ingredients: List<IngredientLineDto>, categories: List<Category>)`, sent by both create and update.
- `RecipeDto(id: Uuid, name, description, ingredients, categories, createdAt: Instant, updatedAt: Instant)`
- `RecipeSummaryDto(id: Uuid, name: String, categories: List<Category>)`
- `RecipeListDto(recipes: List<RecipeSummaryDto>)`

The property names `ingredients`, `categories`, `quantity`, `unit` and `name` are the field error paths that `specs/contract/api-errors` already uses (`ingredients[2].unit`, `categories[1]`). `id` names the item's own UUID; the path parameter is `recipeId`. `categories` is a `List`, not a `Set`, so that a repeated category is still readable and the validator can report it at its index. The property order of `RecipeRequestDto` is the order of its field errors (D5).

### Paths (D3, D11, D13, D20)

```kotlin
public object AuthPaths {
    /** POST, public. Body: SignInRequestDto. 200: TokenPairDto. */
    public const val SIGN_IN: String = "/api/auth/sign-in"
    /** POST, public. Body: RefreshRequestDto. 200: TokenPairDto. */
    public const val REFRESH: String = "/api/auth/refresh"
    /** POST, no body. 204. */
    public const val LOGOUT: String = "/api/auth/logout"
}

public object RecipePaths {
    /** GET: RecipeListDto. POST (RecipeRequestDto): 201 RecipeDto. */
    public const val RECIPES: String = "/api/recipes"
    /** GET: RecipeDto. PUT (RecipeRequestDto): 200 RecipeDto. DELETE: 204. */
    public const val RECIPE: String = "/api/recipes/{recipeId}"
    public fun recipe(id: Uuid): String = "/api/recipes/${id.toHexDashString()}"
}
```

`const val` is a compile-time constant, so `@GetMapping(RecipePaths.RECIPE)` compiles in the backend. The helper writes the UUID in lowercase, as `UuidSerializer` does. The KDoc on each constant is the only place that states the method, the body and the success status; the backend's annotations must match it, and the backend's OpenAPI test (`backend/AGENTS.md` §4) shows the result.

### Limits (D4, D6)

```kotlin
public object RecipeLimits {
    public const val NAME_MAX_LENGTH: Int = 100
    public const val DESCRIPTION_MAX_LENGTH: Int = 5000
    public const val INGREDIENTS_MAX_COUNT: Int = 50
    public const val QUANTITY_MAX_LENGTH: Int = 20
    public const val INGREDIENT_NAME_MAX_LENGTH: Int = 100
}
```

No minimum constants: every minimum is 1 and is checked as `REQUIRED` with `isBlank()`, so `TOO_SHORT` never occurs for these fields. No category maximum: six distinct values of a six-value enum can never exceed six, and a seventh is necessarily a `DUPLICATE`.

### Validators (D5, D12, D17)

Top-level functions, one per request type, each in the request's package:

- `validateRecipe(request: RecipeRequestDto): List<FieldErrorDto>`
- `validateSignIn(request: SignInRequestDto): List<FieldErrorDto>`
- `validateRefresh(request: RefreshRequestDto): List<FieldErrorDto>`

The auth function names follow D17's `validate<Request>()` pattern. Each walks the request's properties in declaration order and adds at most one error per field (`REQUIRED` checked first, then the length):

1. `name`: blank → `REQUIRED`; `length > 100` → `TOO_LONG`, max 100.
2. `description`: `length > 5000` → `TOO_LONG`, max 5000. A blank description is valid.
3. `ingredients`: `size > 50` → `TOO_MANY`, max 50. Then every line by index `i`: `ingredients[i].quantity` (blank → `REQUIRED`; `> 20` → `TOO_LONG`), `ingredients[i].name` (blank → `REQUIRED`; `> 100` → `TOO_LONG`). The unit needs no check; the type guarantees it.
4. `categories`: every index whose value already appeared earlier → `categories[i]` `DUPLICATE`.

Every error carries `min = null`, and `max` only for `TOO_LONG` and `TOO_MANY`, as `specs/contract/api-errors`, "Field errors name the field", requires. A private helper builds the field error, so the null rules live in one place.

Sign-in: `idToken`, then `nonce`, blank → `REQUIRED`. Refresh: `refreshToken` blank → `REQUIRED`. No length check (D12).

### Tests (D19)

In `src/commonTest`, mirroring the packages:
- `auth/AuthDtoTest`: exact JSON in both directions for `SignInRequestDto` (Google and Apple) and `TokenPairDto`, `RefreshRequestDto`; an unknown provider such as `FACEBOOK` or `google` fails to read.
- `auth/AuthValidationTest`: empty, whitespace-only and no-break-space values give `REQUIRED` in field order; a 10000-character ID token passes.
- `auth/AuthPathsTest` and `recipe/RecipePathsTest`: the exact strings; `recipe(id)` of an uppercase-parsed UUID is lowercase and matches the `RECIPE` template with the UUID filled in.
- `recipe/RecipeDtoTest`: exact JSON for `RecipeRequestDto` (empty description and lists written as `""` and `[]`), `RecipeDto`, `RecipeListDto`; a request without `description` fails to read.
- `recipe/RecipeValidationTest`: every scenario of `specs/contract/contract-validation`, plus 0/1, max/max+1 for each text, 50/51 lines, and an emoji counted as two.

### Documentation and breakdown (D2)

- `contract/AGENTS.md` and `contract/CLAUDE.md` (kept identical): current state names the auth and recipe types; §4 gains the rules for `<Area>Paths` (`const val`, method and statuses in KDoc, a helper for each path parameter), `<Area>Limits` and `validate<Request>()` (returns `List<FieldErrorDto>` in field order, edge-tested), and says that each `be-*` chunk adds its own area this way.
- `docs/breakdown/chunks/01-contract.md`: "In scope", "Provides" and "Done when" narrowed to auth and recipes; the two open questions (variety chips, regeneration) marked as moved to `be-planner` and `be-shopping`.
- `08-be-auth`, `16-be-planner`, `19-be-notifications`, `20-be-shopping`, `22-be-households`: a "Notes from `contract-auth-recipe-api`" line saying the chunk adds its request and response types, paths, limits and validators to `contract/` in its own change; for `be-auth` also the profile read and the nonce rule.
- `09-be-recipes`: a note that the types, paths and validator come from the contract, and that the collection order is defined in `specs/contract/domain-recipe`.

## Risks / Trade-offs

- [The backend writes a path or method that differs from the KDoc] → Spring uses the constant, so only the method can differ; the backend's OpenAPI test and the connect chunks' runs against a local backend catch it.
- [Hungarian collation differs between implementations, such as Java's `Collator` and Postgres ICU] → the spec names CLDR `hu`, and its scenarios pin `á` and `cs`; `be-recipes` chooses where to sort and tests those scenarios.
- [A side skips the validator and checks the fields a second way] → `specs/contract/contract-validation`, "Both sides check requests with the contract's validators", forbids it; `be-recipes` and the app's connect chunk test the 400 response against the validator's output.
- [The nonce hash is computed differently on the app and the backend] → both test against the vector in `specs/contract/api-auth-tokens`, "Sign-in is bound to a nonce".
- [The breakdown edits make chunk files disagree with `graph.json`] → only text inside chunk files changes; no dependency or wave moves, so the graph stays valid.
