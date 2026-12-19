# Proposal

## Why

`contract/` builds, but it has no code yet. Before any endpoint DTO can be written, the contract needs a serialization library, one JSON configuration and wire formats that match `specs/contract/api-conventions`, and `be-common` and `app-api-client` need the error model to build on. This slice of the `contract` chunk adds that foundation and proves the formats with tests, so the endpoint DTOs that follow only add types.

## What Changes

- Add kotlinx.serialization to `contract/`: the compiler plugin at the Kotlin version and the runtime library, plus kotlinx-datetime, through the shared catalog `gradle/libs.versions.toml` (D2, D3).
- Add one shared `Json` configuration that the app uses unchanged. It ignores unknown fields and always writes `null` values (D8).
- Add serializers that write timestamps, calendar days, times of day and UUIDs exactly as `api-conventions` defines, and read them strictly. A UUID is read in any letter case (D3, D11).
- Add the error model: `ProblemDto`, `FieldErrorDto`, and the `ErrorCode` and `FieldErrorCode` enums with every code that `api-errors` defines (D9, D10).
- Add the `Category` and `MeasurementUnit` enums. Their English constant names are also their keys on the wire (D4–D7).
- Arrange the code in one sub-package per area under `com.prekogdevs.csuporka.contract` (`.json`, `.error`, `.recipe`). Name request and response types with a `Dto` suffix, and give no property a default value (D12–D14).
- Add exact-JSON round-trip tests in `commonTest`, which run on the JVM in CI and on the iOS simulator locally (D15).
- **BREAKING** (spec only): the keys of the categories and units change from Hungarian and lowercase keys (`főzelék`, `dkg`, `db`, …) to English UPPER_SNAKE_CASE keys (`VEGETABLE_STEW`, `DECAGRAM`, `PIECE`, …). No code uses the old keys yet (D5, D6).
- Update `contract/AGENTS.md` and `contract/CLAUDE.md`, which today say the contract has no source code.

Endpoint DTOs, paths and auth payloads are not part of this change (D1).

## Capabilities

### New Capabilities

- `contract/contract-serialization`: how the contract turns its types into JSON and back: the shared configuration, strict reading, and the tests that guard the wire format.

### Modified Capabilities

- `contract/domain-recipe`: the category and unit keys become English (requirements "Categories are a fixed set" and "Ingredient lines").
- `contract/api-conventions`: the example keys and scenarios of requirement "Fixed-list keys are the same on both sides" use the new keys.

## Shared Specs

This change adds:
- `specs/contract/contract-serialization` (new), every requirement.

It modifies:
- `specs/contract/domain-recipe`, "Categories are a fixed set" and "Ingredient lines".
- `specs/contract/api-conventions`, "Fixed-list keys are the same on both sides".

It implements, for the app's side of the wire:
- `specs/contract/api-conventions`: "Field names follow the contract", "Fixed-list keys are the same on both sides", "Timestamps are UTC with milliseconds", "Calendar days and times of day are in Budapest time" (the formats only), "Documented fields are always present", "Unknown fields are ignored" and "UUIDs are lowercase and case-insensitive".
- `specs/contract/api-errors`: "Errors are problem details with a stable code", "Field errors name the field", "Field error codes", and the codes of "Request error codes", "Authentication error codes", "Not-found error codes" and "Conflict error codes", as types.

It depends on:
- `specs/contract/contract-build`: "Library versions come from the shared catalog", "The contract's public surface is explicit" and "Contract changes are checked automatically".

## Impact

- **New code**: `contract/src/commonMain` (JSON configuration, serializers, error model, fixed lists) and `contract/src/commonTest`.
- **Changed files**: `contract/build.gradle.kts`, `gradle/libs.versions.toml`, `contract/AGENTS.md`, `contract/CLAUDE.md`.
- **Dependencies**: kotlinx-serialization-json and kotlinx-datetime become API dependencies of the contract, so `backend/` and `mobile/` get them when they include it.
- **Other builds**: unchanged. `be-common` makes the backend's Jackson match these formats and keys, and `app-api-client` installs the shared `Json` in Ktor.
- **CI**: the existing workflow now runs real tests in `jvmTest`. The workflow itself does not change.
