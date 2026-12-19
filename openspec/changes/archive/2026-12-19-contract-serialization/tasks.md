# Tasks

## 1. Dependencies

- [x] 1.1 Look up the latest stable releases of kotlinx-serialization-json and kotlinx-datetime on Maven Central. Add them to `gradle/libs.versions.toml` together with `kotlin-test` and the plugin `kotlinSerialization`, using the keys from design, "Catalog and dependencies". Record the chosen versions in this task. Verify the file parses by completing 1.2
  - Result: kotlinx-serialization-json 1.13.0 and kotlinx-datetime 0.9.0, the newest stable versions in Maven Central's metadata on 2026-12-19. The `0.9.0-0.6.x-compat` variant was not taken: it exists only for the deprecated `kotlinx.datetime.Instant`
- [x] 1.2 In `contract/build.gradle.kts`, apply the serialization plugin, add both libraries as `api` to `commonMain`, and add `kotlin-test` to `commonTest`. Verify that `./gradlew build` inside `contract/` succeeds with Kotlin 2.5.0, and that `./gradlew dependencies --configuration jvmCompileClasspath` lists both libraries at the recorded versions

## 2. JSON configuration and serializers

- [x] 2.1 Add `ContractJson` in `com.prekogdevs.csuporka.contract.json` with the settings from design, "JSON configuration". Write `ContractJsonTest`, using a test-only `@Serializable` class with a required list and a nullable property without a default. Verify it with `./gradlew jvmTest`:
  - an unknown field is skipped;
  - a missing field fails with `SerializationException`;
  - a `null` in a required field fails;
  - a nullable property is written as `null`.

  This covers spec `contract/contract-serialization`, "The app uses the contract's JSON configuration", "Missing fields and unexpected nulls fail to read" and "Unknown fields are skipped when read".
- [x] 2.2 Add `InstantSerializer` as in design, "Serializers". Write `InstantSerializerTest` with one test per scenario of spec "Written forms match the API conventions" (timestamps) and "Timestamps are read only in the written form". Verify with `./gradlew jvmTest`
- [x] 2.3 Add `LocalDateSerializer` and `LocalTimeSerializer`. Write their tests for the calendar-day and time-of-day scenarios of spec "Written forms match the API conventions" and "Calendar days and times of day are read only in the written form", including `2026-02-30`. Verify with `./gradlew jvmTest`
- [x] 2.4 Add `UuidSerializer`. Write `UuidSerializerTest`: lowercase written form, an uppercase UUID read and written back in lowercase, `not-a-uuid` and a UUID without dashes failing (spec "UUIDs are read in any letter case"). Verify with `./gradlew jvmTest`

## 3. Error model

- [x] 3.1 Add `ErrorCode` and `FieldErrorCode` in `com.prekogdevs.csuporka.contract.error`, with the codes listed in design, "Error model". Write `ErrorCodeTest`, which compares both enums' names with the lists copied from `openspec/specs/contract/api-errors/spec.md`. Verify with `./gradlew jvmTest`, and re-check by hand that every code in that spec appears in the test's lists (spec "Error codes are complete")
- [x] 3.2 Add `ProblemDto` and `FieldErrorDto` as in design, "Error model". Write `ProblemDtoTest`. Verify with `./gradlew jvmTest`. It covers spec "Every contract type has an exact-JSON test", "Missing fields and unexpected nulls fail to read" and "Fixed-list keys are read exactly":
  - the exact JSON of a `VALIDATION_FAILED` problem with a `TOO_LONG` and a `REQUIRED` field error, both directions;
  - the exact JSON of a `NOT_FOUND` problem with an empty list, both directions;
  - a body with `type` and `instance` that is read and written back without them;
  - a missing `fieldErrors` failing;
  - a `null` code failing;
  - the code `TEAPOT` failing.

## 4. Fixed lists

- [x] 4.1 Add `Category` and `MeasurementUnit` in `com.prekogdevs.csuporka.contract.recipe` with the constants of decisions D7. Write `FixedListTest`: the exact JSON key of every constant, `decagram` failing and `gerezd` failing (spec "Fixed-list keys are read exactly", and the delta of `contract/domain-recipe`). Verify with `./gradlew jvmTest`

## 5. Documentation

- [x] 5.1 Update `contract/AGENTS.md` and an identical `contract/CLAUDE.md` as in design, "Documentation":
  - the current state;
  - the package layout;
  - the `Dto` suffix;
  - no default values;
  - per-property serializers;
  - the exact-JSON test rule.

  Verify each statement against the code, and that `diff contract/AGENTS.md contract/CLAUDE.md` prints nothing.

## 6. Whole-build check

- [x] 6.1 Run `./gradlew build` inside `contract/` on the Mac. Verify that it succeeds, and that the test reports under `contract/build/test-results/` include both `jvmTest` and `iosSimulatorArm64Test` with the same test count and no failures (spec "Every contract type has an exact-JSON test", scenario "Tests on both platforms")
- [x] 6.2 Run `./gradlew jvmJar jvmTest` inside `contract/`, as CI does, and verify it succeeds. Then run `openspec validate contract-serialization --strict` and verify the change is valid
