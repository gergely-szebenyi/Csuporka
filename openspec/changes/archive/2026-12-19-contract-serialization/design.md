# Design

## Context

See proposal.md, "Why". `contract/` is a single-project KMP build (JVM, `iosArm64`, `iosSimulatorArm64`) with `explicitApi()` and `allWarningsAsErrors`, and no source sets yet. The shared catalog `gradle/libs.versions.toml` holds only `kotlin = 2.5.0` and the `kotlinMultiplatform` plugin. `mobile/gradle/libs.versions.toml` already names `kotlin-test` (`org.jetbrains.kotlin:kotlin-test`, version.ref `kotlin`). CI runs `./gradlew jvmJar jvmTest` on Linux.

## Goals / Non-Goals

**Goals:**
- Serializers, a JSON configuration and error model types that meet `specs/contract/contract-serialization`.
- Tests that pin every written form and every rejection that spec names.

**Non-Goals:**
- Mapping each `ErrorCode` to its HTTP status in the contract. The backend owns the status; the problem body carries it (D10).
- A `SerializersModule` or contextual serializers: properties name their serializer directly (see below).
- Resource files for the expected JSON: the texts live in the test sources (see Tests).

## Decisions

### Catalog and dependencies (D2, D3)

The shared catalog gains:

```
[versions]   kotlinxSerialization, kotlinxDatetime
[libraries]  kotlinx-serialization-json, kotlinx-datetime, kotlin-test (same entry as mobile/)
[plugins]    kotlinSerialization = org.jetbrains.kotlin.plugin.serialization, version.ref kotlin
```

- The runtime versions are the latest stable releases on Maven Central at apply time. The task that adds them records the chosen versions and checks that they build with Kotlin 2.5.0 (see Risks).
- `commonMain` declares both libraries as `api`: `kotlin.time.Instant` comes from the stdlib, but `LocalDate`, `LocalTime` and `Json` appear in the contract's public API. The consumers therefore need them on their compile classpath.
- `commonTest` uses `kotlin-test`.

### Packages and names (D12, D13)

```
com.prekogdevs.csuporka.contract.json     ContractJson, InstantSerializer, LocalDateSerializer,
                                          LocalTimeSerializer, UuidSerializer
com.prekogdevs.csuporka.contract.error    ProblemDto, FieldErrorDto, ErrorCode, FieldErrorCode
com.prekogdevs.csuporka.contract.recipe   Category, MeasurementUnit
```

Everything listed is `public` (explicit API). The four serializers are `public object`s, so later DTOs in any package can name them.

### JSON configuration (D8, D14)

`ContractJson` is one `public val` of type `Json`:
- `ignoreUnknownKeys = true` (spec: "Unknown fields are skipped when read").
- `explicitNulls = true`, `encodeDefaults = true`, `coerceInputValues = false`, `isLenient = false`, no pretty printing. Most of these are the library's defaults. They are set explicitly anyway, so the configuration does not change silently when a default changes.
- No property in any contract type has a default value (D14). With `explicitNulls = true`, a nullable property without a default is required too, so a missing `min` fails as well, and `null` is always written.

### Serializers (D3, D11)

Each serializer is a `KSerializer` with a `PrimitiveSerialDescriptor` of kind `STRING`:

- **InstantSerializer**:
  - Writes the instant cut to whole milliseconds (`Instant.fromEpochMilliseconds(value.toEpochMilliseconds())`) in UTC, in a fixed kotlinx-datetime format: date, `T`, `HH:mm:ss`, `.`, exactly three fraction digits, `Z`.
  - Reads with the same fixed format, so any other form throws.
- **LocalDateSerializer**: a fixed format of four-digit year, `-`, month, `-`, day, for both writing and reading.
- **LocalTimeSerializer**: a fixed format of hour, `:`, minute, for both writing and reading.
- **UuidSerializer**: writes `Uuid.toString()` (lowercase hex with dashes). Reads with `Uuid.parseHexDash`, which accepts either letter case and only the canonical 8-4-4-4-12 form.

Every failure while reading surfaces as a `SerializationException` (an `IllegalArgumentException` subtype), the same type kotlinx.serialization throws for a missing field or an unknown enum key. Callers then need to catch one type. A parse error from kotlinx-datetime or `Uuid` is rethrown as a `SerializationException`.

Later DTOs use the serializers per property, with `@Serializable(with = InstantSerializer::class)`. The library's built-in serializers for these types write other forms, such as a variable number of fraction digits. That is why every DTO has an exact-JSON test (spec: "Every contract type has an exact-JSON test"). A property that forgets its serializer fails that test.

### Error model (D9, D10)

- `ErrorCode` holds the 13 codes of `specs/contract/api-errors`:
  - `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE`
  - `UNAUTHENTICATED`, `INVALID_PROVIDER_TOKEN`, `INVALID_REFRESH_TOKEN`
  - `NOT_FOUND`, `ROUTE_NOT_FOUND`
  - `DAY_ALREADY_PLANNED`, `PAST_DAY_READ_ONLY`, `LIMIT_REACHED`, `CONFLICT`
  - `INTERNAL_ERROR`
- `FieldErrorCode` holds the seven codes: `REQUIRED`, `TOO_SHORT`, `TOO_LONG`, `TOO_MANY`, `DUPLICATE`, `INVALID_VALUE`, `OUT_OF_RANGE`.
- `ProblemDto(status: Int, code: ErrorCode, title: String, detail: String, fieldErrors: List<FieldErrorDto>)`.
- `FieldErrorDto(field: String, code: FieldErrorCode, min: Int?, max: Int?)`.
- All four types are `@Serializable`. The enums need no `@SerialName`, because the constant name is the key (D6).

### Fixed lists (D4–D7)

`Category` and `MeasurementUnit` are `@Serializable` enums with the constants of D7, in the order the domain spec lists them. No labels: the apps own them.

### Tests (D15)

`commonTest` has one test class per production file group:
- `json/InstantSerializerTest`, `json/LocalDateSerializerTest`, `json/LocalTimeSerializerTest` and `json/UuidSerializerTest`: written forms and rejections, one test per scenario in the spec.
- `json/ContractJsonTest`: unknown fields are skipped, a missing field fails, an unexpected `null` fails.
- `error/ProblemDtoTest`: the exact JSON of a problem with and without field errors, both directions, and the `type`/`instance` scenario.
- `error/ErrorCodeTest`: the complete list of names against a list copied from the spec, for both enums.
- `recipe/FixedListTest`: the exact key of every `Category` and `MeasurementUnit` constant, a lowercase key that fails, and an unknown key that fails.

Expected JSON is written as compact Kotlin raw strings in the test, next to the value it belongs to. kotlinx.serialization writes properties in declaration order, so the text is stable. Encoding is checked with `assertEquals(expectedText, ContractJson.encodeToString(value))`, and decoding with `assertEquals(value, ContractJson.decodeFromString(expectedText))`. Rejections use `assertFailsWith<SerializationException>`.

Because the tests are in `commonTest`, `jvmTest` runs them in CI, and `./gradlew build` on the Mac also runs `iosSimulatorArm64Test`.

### Documentation

`contract/AGENTS.md` and `contract/CLAUDE.md` (identical) are updated:
- "Current state" now says the contract has its serialization foundation.
- A new section gives the package layout (D12), the `Dto` suffix (D13), the no-defaults rule (D14), the per-property serializers, and the exact-JSON test rule.

## Risks / Trade-offs

- **No runtime release built against Kotlin 2.5.0** → kotlinx.serialization keeps runtime and plugin compatible across minor Kotlin versions. If the build or a test fails on a mismatch, stop and report rather than pin an older Kotlin.
- **A DTO property uses the built-in serializer instead of the contract's** → the exact-JSON test of that DTO fails, because the forms differ.
- **iOS tests do not run in CI** → `contract/AGENTS.md` already requires `./gradlew build` on the Mac before pushing a contract change. The tests are common code, so only platform behavior of kotlinx-datetime parsing can differ, and the iOS run covers that.
- **`ErrorCode` drifts from the spec** → `ErrorCodeTest` copies the spec's list. A change that adds a code to the spec must update both, as spec "Error codes are complete" requires.
- **The backend's Jackson writes keys or formats differently** → out of this change; `be-common` tests the backend's JSON against these formats (`api-conventions` D31).
- **New API dependencies reach the consumers** → kotlinx-serialization-json and kotlinx-datetime reach `backend/` and `mobile/`. Neither build includes the contract yet, so nothing changes for them now.

## Migration Plan

None. The contract has no consumers yet, and the changed keys were never sent.
