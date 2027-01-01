# Csuporka contract – agent instructions

The shared Kotlin Multiplatform contract of Csuporka: the request and response types that the
backend and the mobile app both use. Base package: `com.prekogdevs.csuporka.contract`. Project
context: `../docs/breakdown/OVERVIEW.md` and `../docs/breakdown/chunks/01-contract.md`.

## 1. Decisions: never assume, always ask

- Never fill a gap with a "sensible default". If a type, a field, a name or a rule is not specified
  by me, by this file, by the chunk docs or by the specs in `../openspec/specs/contract/`, stop and
  ask.
- The behavior both sides must agree on (field limits, error codes, wire formats) lives in
  `../openspec/specs/contract/`. The Kotlin code here defines paths, field names and types. Don't
  restate one in the other.

## 2. What this build is

- A standalone Gradle build, one of three sibling builds (`contract/`, `backend/`, `mobile/`).
  There is no root build.
- It is a library, not an application. `backend/` and `mobile/` depend on
  `com.prekogdevs.csuporka:contract` and compile it from this folder through
  `includeBuild("../contract")`, with no published version in between.
- Single-project build: the root project is the library. No Android Gradle plugin, so the folder
  opens in IntelliJ IDEA.
- Current state: the shared JSON configuration, the serializers for timestamps, calendar days,
  times of day and UUIDs, the error model, the fixed lists of categories and units, and the auth
  and recipe areas: the sign-in, refresh and logout types and paths (`.auth`), and the recipe
  types, paths, limits and validator (`.recipe`), and the profile type and path (`.profile`). The other areas (plan, shopping list, household,
  notifications, account) are added by the `be-*` chunk that builds each feature, in its own
  change. Neither `backend/` nor `mobile/` includes this build yet; their scaffolding chunks
  (`be-scaffolding`, `app-scaffolding`) wire it in.

## 3. Build settings

- Kotlin Multiplatform, Kotlin version from the shared catalog `../gradle/libs.versions.toml`
  (imported as `libs`). Don't write versions in this build's own files.
- Targets: `jvm()` (used by the backend and by the Android app), `iosArm64()` and
  `iosSimulatorArm64()`. No Android target.
- JVM bytecode 11. The Gradle daemon runs on JDK 21 (`gradle/gradle-daemon-jvm.properties`).
- Explicit API mode: every public declaration states its visibility.
- Warnings are errors: fix a warning, don't suppress it or lower the setting.

## 4. Code rules

- Serialization: kotlinx.serialization. The app reads and writes every body with `ContractJson`
  (`.json`), unchanged. The backend uses its own Jackson, set up to write the same JSON.
- One sub-package per area under `com.prekogdevs.csuporka.contract`: `.json` (configuration and
  serializers), `.error` (error model), `.auth` (sign-in, refresh, logout), `.recipe` (recipes,
  categories, units), `.profile` (the signed-in user's profile). New areas follow the pattern, such as `.plan` and `.shopping`; each `be-*`
  chunk adds its own area's types, paths, limits and validators the way the rules below describe.
- Request and response types end in `Dto` (`ProblemDto`, later `RecipeDto`). Enums have no suffix.
- No property has a default value: a missing field must fail when read, and code must fill every
  property. A nullable property is written as `null`, never left out.
- A fixed list is an enum whose constant name is its key on the wire, such as `VEGETABLE_STEW`. No
  `@SerialName`. English names only.
- Every `Instant`, `LocalDate`, `LocalTime` and `Uuid` property names its serializer from `.json`
  with `@Serializable(with = ...)`. The library's built-in serializers write other forms.
- Every type sent as JSON has a test in `src/commonTest` with its exact expected JSON text, checked
  in both directions. A field that forgets its serializer, or is renamed, fails that test.
- An error code added to `../openspec/specs/contract/api-errors/spec.md` (or another spec) is
  added to `ErrorCode` and to `ErrorCodeTest` in the same change.
- Paths: one `<Area>Paths` object per area (`AuthPaths`, `RecipePaths`) with `const val` path
  strings, so the backend's Spring annotations can use them. Path parameters are written as
  `{name}`, such as `{recipeId}`. The KDoc of each path states its methods, their bodies and their
  success statuses; the backend's mapping must match it. Every path with a parameter has a helper
  function that fills it in for the app, such as `RecipePaths.recipe(id)`. A test checks the exact
  strings and the helpers.
- Limits: one `<Area>Limits` object per area (`RecipeLimits`) with the field limits of the area's
  domain spec as `const val`. Lengths are `String.length`; a minimum of 1 is checked as `REQUIRED`
  with `isBlank()` and gets no constant.
- Validators: one top-level `validate<Request>()` function per request type that has field rules
  (`validateRecipe`, `validateSignIn`, `validateRefresh`), in the request's package. It returns
  `List<FieldErrorDto>`: empty when valid, otherwise exactly the field errors of the 400 response,
  in the order of the request's properties, list items by index, a field's own error before its
  items'. At most one error per field, `REQUIRED` first. Build each error with the internal
  `fieldError()` helper in `.error`, which applies the `min`/`max` rules. The backend and the app
  both call the validator and never check the same rules a second way. Tests cover every edge:
  empty and one character, the maximum and one over it, whitespace only, an emoji counted as two.

## 5. Changing the contract

- A change here is cross-build: it compiles into both `backend/` and `mobile/`.
- A breaking change (removing or renaming a field, or making it required) breaks both sides at
  once. It is a decision: propose it and ask first.

## 6. Commands

Run from `contract/`:

- `./gradlew build` – compile every target and run the tests (needs a Mac with Xcode for iOS)
- `./gradlew jvmJar jvmTest` – the JVM side only, as CI runs it
- `./gradlew mutationReport` – PIT changes the code in small ways, runs the JVM tests on each change
  and writes the ones no test notices to `build/reports/pitest/index.html`. Use the full task name.
  `-Pmutation.threads` and `-Pmutation.minScore` work as in `mobile/`. Nothing enforces a minimum, and
  CI doesn't run it. The plugin is in `../mutation-testing`; its own tests run with
  `./gradlew -p ../mutation-testing test`.

## 7. CI

`../.github/workflows/contract.yml` builds the JVM side on Linux on every push that changes
`contract/`, `gradle/libs.versions.toml` or the workflow itself. The iOS targets are not built in
CI: run `./gradlew build` on the Mac before pushing a contract change.

## 8. Git workflow

- Solo project: commit directly on `main`, no feature branches.
- Ask before pushing to origin.
