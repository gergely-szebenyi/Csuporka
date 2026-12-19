# Decisions: contract-serialization

Chunk: `contract` (second slice: the serialization foundation; endpoint DTOs follow in a later change)
Confirmed by the user on 2026-12-19.

## Summary

This change gives `contract/` its serialization foundation: kotlinx.serialization, one shared `Json` configuration, strict wire formats for timestamps, calendar days, times of day and UUIDs, the error model types, and the fixed lists of categories and measurement units as enums with English keys. It proves the wire format with exact-JSON round-trip tests on JVM and iOS. It adds the spec `specs/contract/contract-serialization` and changes the category and unit keys in `domain-recipe` and `api-conventions` to English. Endpoint DTOs, paths and auth payloads come in a later `contract` change.

## Decisions

### D1: Scope

- **Question**: What should this contract change cover, given that no endpoint is specified yet?
- **Decision**: Only the foundation: the serialization library, the shared `Json` configuration, date, time and UUID handling, the error model (problem body, field errors, error codes), the `Category` and `MeasurementUnit` enums, round-trip tests, and the spec changes those require. No endpoint DTOs, paths or methods.
- **Alternatives**: The foundation plus the domain types that the specs already define (recipe, ingredient line, plan entry, shopping list item, household, user, token pair), without endpoints; every DTO and endpoint of every domain now, as the breakdown describes, which needs the open feature questions settled first.
- **Why**: not given. The recommended small option; `be-common` and `app-api-client` can build on it.
- **Depends on**: none

### D2: Serialization library

- **Question**: Which serialization library does the contract use?
- **Decision**: kotlinx.serialization. The compiler plugin has the Kotlin version (2.5.0); the runtime library is the latest stable release that works with Kotlin 2.5.0. Contract types are annotated `@Serializable`. The backend keeps serializing with Jackson (`api-conventions` D31).
- **Alternatives**: A contract without serialization annotations, with the app writing a serializer for every type by hand.
- **Why**: not given. It is multiplatform, Ktor uses it, and it works on iOS without reflection.
- **Depends on**: none

### D3: Kotlin types for dates, times and UUIDs

- **Question**: Which Kotlin types represent timestamps, calendar days, times of day and UUIDs in the contract?
- **Decision**: `kotlin.time.Instant` for timestamps, `kotlinx.datetime.LocalDate` for calendar days, `kotlinx.datetime.LocalTime` for times of day, `kotlin.uuid.Uuid` for UUIDs. The backend's Jackson support for these types belongs to `be-common`.
- **Alternatives**: `String` for every date and UUID, converted by each side.
- **Why**: not given. The compiler checks them, and a malformed value cannot get into an object.
- **Depends on**: D2

### D4: Fixed lists

- **Question**: How are the fixed lists (categories, measurement units) represented in the contract?
- **Decision**: As Kotlin enums. An unknown key fails when read, which matches `MALFORMED_REQUEST` in `specs/contract/api-errors`.
- **Alternatives**: Plain `String` with a separate list of allowed keys.
- **Why**: not given
- **Depends on**: D2

### D5: English names

- **Question**: Should the fixed lists use English names, and how far should that go?
- **Decision**: English in the code and on the wire. The keys in `specs/contract/domain-recipe` (`főzelék`, `dkg`, `db`, `ek`, `tk`, `kk`, `csipet` and the rest) and the examples in `specs/contract/api-conventions` change to the English keys. What the user sees stays the app's own label.
- **Alternatives**: English enum names with the Hungarian keys kept on the wire; English for categories only, with the units kept as Hungarian abbreviations.
- **Why**: The user does not want Hungarian and English names mixed (such as `FOZELEK` next to `MEAT`). Changing the keys is cheap now, because nothing uses them yet.
- **Depends on**: D4

### D6: Key format

- **Question**: What form does a fixed-list key take on the wire?
- **Decision**: Exactly the enum constant's name in UPPER_SNAKE_CASE, such as `VEGETABLE_STEW` or `TABLESPOON`, the same style as the error codes. No `@SerialName` is needed.
- **Alternatives**: camelCase keys (`vegetableStew`), which need `@SerialName` on every value and matching Jackson settings.
- **Why**: not given. Jackson writes an enum by its name by default, so the two sides cannot drift apart.
- **Depends on**: D5

### D7: Names of the fixed-list values

- **Question**: What are the English names of the categories and units?
- **Decision**: `Category`: `VEGETABLE_STEW` (főzelék), `MEAT`, `FISH`, `RICE`, `POTATO`, `PASTA`. `MeasurementUnit`: `GRAM` (g), `DECAGRAM` (dkg), `KILOGRAM` (kg), `MILLILITER` (ml), `DECILITER` (dl), `LITER` (l), `PIECE` (db), `TABLESPOON` (ek), `TEASPOON` (tk), `COFFEE_SPOON` (kk), `PINCH` (csipet). The unit enum is named `MeasurementUnit` because `Unit` clashes with Kotlin's built-in `Unit`.
- **Alternatives**: `VEGETABLE_DISH` for főzelék.
- **Why**: not given. Whole English words, no abbreviations.
- **Depends on**: D5, D6

### D8: Shared JSON configuration

- **Question**: Where does the JSON configuration (unknown fields, nulls, defaults) live?
- **Decision**: In the contract, as one shared `Json` instance that the app's Ktor client uses unchanged. It ignores unknown fields and always writes `null` values.
- **Alternatives**: In `app-api-client`, with the contract's tests using their own configuration.
- **Why**: not given. The round-trip tests then test exactly the configuration the app runs with.
- **Depends on**: D2

### D9: Error code types

- **Question**: What type do the error code and the field error code have?
- **Decision**: Both are enums: `ErrorCode` and `FieldErrorCode`. A feature chunk adds a code by extending `ErrorCode` in the contract.
- **Alternatives**: `ErrorCode` as `String`, because it grows, with `FieldErrorCode` as an enum.
- **Why**: not given. Without API versioning the backend and the app change together, so the app never gets a code it does not know.
- **Depends on**: D4

### D10: Problem body fields

- **Question**: Which fields does the contract's problem type have?
- **Decision**: `ProblemDto` has `status`, `code`, `title`, `detail` and `fieldErrors`, all required and non-null. `FieldErrorDto` has `field`, `code`, `min` and `max`, with `min` and `max` nullable as `specs/contract/api-errors` defines. The RFC 9457 fields `type` and `instance` are left out; the app ignores them as unknown fields.
- **Alternatives**: The full RFC 9457 set, with `type` and `instance` nullable.
- **Why**: not given. Only what the app uses.
- **Depends on**: D8, D9, D13

### D11: Strict reading of wire formats

- **Question**: How strictly does the contract's serializer read the wire formats?
- **Decision**: Strictly. A timestamp is accepted only as UTC with exactly three digits of milliseconds and a `Z` suffix (`2026-12-18T09:15:30.123Z`); a calendar day only as `YYYY-MM-DD`; a time of day only as `HH:mm`. A UUID is accepted in any letter case, as `specs/contract/api-conventions` requires, and always written in lowercase. Writing always produces exactly these forms.
- **Alternatives**: Lenient reading of any valid ISO 8601 UTC time, cut to milliseconds.
- **Why**: not given. A drift in the backend's Jackson settings shows up at once instead of staying hidden. The strict reading of calendar days and times of day was proposed by the agent in the summary and confirmed by the user.
- **Depends on**: D3

### D12: Package layout

- **Question**: How are the contract's types arranged into packages under `com.prekogdevs.csuporka.contract`?
- **Decision**: One sub-package per area, such as `.json` (the `Json` configuration and the serializers), `.error` (the error model) and `.recipe` (`Category`, `MeasurementUnit`). Later areas follow the same pattern (`.auth`, `.plan`, `.shopping`).
- **Alternatives**: One flat package.
- **Why**: not given. Easier to find one's way as the contract grows.
- **Depends on**: none

### D13: Naming of request and response types

- **Question**: How are request and response types named? This also applies to later DTO changes.
- **Decision**: With a `Dto` suffix, such as `ProblemDto`, `FieldErrorDto`, later `RecipeDto`. Enums have no suffix (`Category`, `ErrorCode`).
- **Alternatives**: No suffix (`Problem`, `Recipe`, `CreateRecipeRequest`).
- **Why**: not given. Mapping code shows at once which type is the wire type and which is the app's or the backend's own model.
- **Depends on**: none

### D14: Default values

- **Question**: May properties of contract types have default values?
- **Decision**: No. No property has a default value, so a missing field fails when read, as `specs/contract/api-conventions` ("Documented fields are always present") requires, and code must fill every property.
- **Alternatives**: Defaults for lists (`emptyList()`) and nullable properties (`null`).
- **Why**: not given. A missing field would otherwise be accepted silently and hide a backend bug.
- **Depends on**: D8

### D15: Tests

- **Question**: What round-trip tests does the contract get?
- **Decision**: An exact expected JSON text per type. Each test checks that the object encodes to exactly that text and that the text decodes to an equal object, plus the rejections of D11 and D14 (malformed formats, unknown keys, missing fields) and that unknown fields are ignored. The tests live in `commonTest`, so they run on the JVM (in CI) and on the iOS simulator (in a local `./gradlew build`).
- **Alternatives**: Encode-decode equality only, which stays green when a field is renamed.
- **Why**: not given. Catches renamed fields and changed formats.
- **Depends on**: D8, D11, D14

### D16: Spec layout

- **Question**: Where do the serialization rules go in the specs?
- **Decision**: A new spec `specs/contract/contract-serialization`. The change also modifies `specs/contract/domain-recipe` and `specs/contract/api-conventions` (D5).
- **Alternatives**: Extend `specs/contract/contract-build`.
- **Why**: not given. `contract-build` is about the build, this one about JSON.
- **Depends on**: D5

## Facts

- `kotlin.uuid.Uuid` and `kotlin.time.Instant` compile in `contract/` with Kotlin 2.5.0, `explicitApi()` and `allWarningsAsErrors` without any opt-in, so both are stable. — source: a temporary probe class compiled with `./gradlew compileKotlinJvm` on 2026-12-19, then deleted
- The kotlinx.serialization compiler plugin is released with each Kotlin version; the runtime library is versioned separately. — source: https://github.com/Kotlin/kotlinx.serialization (README)
- Since kotlinx-datetime 0.7.0, `kotlinx.datetime.Instant` is deprecated in favor of `kotlin.time.Instant`; 0.8.0 was released in May 2026. — source: https://github.com/Kotlin/kotlinx-datetime/releases
- The backend serializes with Jackson 3 (`tools.jackson`), and its JSON settings must write and read the same field names and keys as the contract's serializer. — source: `backend/AGENTS.md` §2, `openspec/specs/contract/api-conventions`, "Fixed-list keys are the same on both sides"
- Request and response types live in `contract/`; enums are schema enums in the backend's OpenAPI schema; polymorphic types use an explicit discriminator. — source: `backend/AGENTS.md` §4
- Field errors carry `field`, `code`, `min` and `max`. — source: `openspec/specs/contract/api-errors`, "Field errors name the field"; `api-conventions` decisions D16
- Wire formats for timestamps, calendar days, times of day and UUIDs. — source: `openspec/specs/contract/api-conventions`
- The contract CI runs `./gradlew jvmJar jvmTest` on Linux; iOS targets are built locally. — source: `.github/workflows/contract.yml`, `contract/AGENTS.md`
- The contract currently has no source code. — source: `contract/` tree

## Out of scope

- Endpoint DTOs, paths and methods, auth payloads (sign-in, token pair, refresh): the next `contract` change.
- Shared field limits and validators in the contract: the next `contract` change.
- Whether variety chips are computed by the client or the server, and shopping list regeneration: the next `contract` change, or `be-planner` and `be-shopping`.
- Jackson settings that write and read the contract's formats and keys on the backend: `be-common`.
- Installing the shared `Json` in the app's Ktor client: `app-api-client`.
- Permanent `includeBuild("../contract")` in `backend/` and `mobile/`: `be-scaffolding`, `app-scaffolding`.
- Labels shown for categories and units, and the language of user-facing text: the app chunks (`app-scaffolding`, `app-recipes-ui`).
- Main flow, empty, loading and failed states, household ownership, data lifecycle, user-facing text: not applicable, this change adds no feature behavior.
- CI changes: not needed, the existing workflow already runs `jvmTest`.

## Deferred

None
