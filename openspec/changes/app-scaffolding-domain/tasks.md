# Tasks

## 1. Dependencies

- [x] 1.1 Add `libs.kotlinx.datetime` to `commonMain` and `libs.assertk` to `commonTest` in `mobile/shared/build.gradle.kts` (design, "Dependencies"). Verify that `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test` passes in `mobile/`, and that `git diff gradle/libs.versions.toml` is empty.

## 2. Result and error types

- [x] 2.1 Add `domain/result/Result.kt` and `DomainError.kt` (design, "Result"), and `ResultTest` with the cases in design ("Tests"). Verify that `ResultTest` passes in `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test`.
- [x] 2.2 Add `DataError.kt`, `FieldError.kt` and `FieldErrorMapping.kt` (design, "DataError", "FieldError"). Verify all of the following:
  - `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes with warnings as errors;
  - each of the 13 codes in the contract's `ErrorCode.kt` appears in the KDoc of exactly one `DataError` case;
  - the `when` in `FieldErrorMapping.kt` has no `else` branch.

## 3. Models

- [x] 3.1 Add the five ID value classes, the `Category` and `MeasurementUnit` enums, and the models `User`, `Household`, `Recipe`, `IngredientLine`, `RecipeSummary`, `RecipeDraft`, `PlanEntry`, `ShoppingList` and `ShoppingItem`, in the packages listed in design ("Packages and files", "Models"). Verify all of the following:
  - `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes;
  - no model has a field that the `domain-*` specs do not define, and none has a created or updated time;
  - no model has an `init` block or a `require` call.

## 4. Recipe mapping, check and labels

- [x] 4.1 Add `RecipeMapping.kt` and `RecipeMappingTest` (design, "Enums and their mapping", "Tests"). Verify that `RecipeMappingTest` passes on the Android host and on the iOS simulator, and that no `when` in `RecipeMapping.kt` has an `else` branch.
- [x] 4.2 Add the 17 strings to `composeResources/values/strings.xml`, then `RecipeLabels.kt` and `RecipeLabelsResourceTest`, and the `*ResourceTest` host filter (design, "Labels", "Tests", "Dependencies and the host test filter"; D17). Verify all of the following:
  - `RecipeLabelsResourceTest` passes in `./gradlew :shared:iosSimulatorArm64Test` and in `./gradlew :shared:connectedAndroidDeviceTest` on a running emulator;
  - `./gradlew :shared:testAndroidHostTest` passes and does not run it.
- [x] 4.3 Add `RecipeValidation.kt` with `RecipeDraft.validate()`, and `RecipeValidationTest` with the cases in design ("Recipe check", "Tests"). Verify all of the following:
  - `RecipeValidationTest` passes on the Android host and on the iOS simulator;
  - each scenario of `specs/mobile/app-recipes` has at least one test that covers it.

## 5. Documentation

- [x] 5.1 Update the docs to the new state:
  - `mobile/AGENTS.md` §3: add "Decided in `app-scaffolding-domain`" (the `Result` type, `DataError`, the models and the enums in `.domain`, with the recipe check in `.domain.recipe`), and update "Current state";
  - `mobile/AGENTS.md` §6 and §7: tests that read Compose resources are named `*ResourceTest`, and the host tests skip them, as they skip `*UiTest` (D17);
  - `docs/breakdown/chunks/03-app-scaffolding.md`: item 3 of "Changes";
  - `docs/breakdown/OVERVIEW.md`: the `mobile/` line under the current state.

  Verify all of the following:
  - every decision the docs cite exists in `openspec/changes/app-scaffolding-domain/decisions.md`;
  - every path they name exists;
  - `grep -n "interview pending\|domain change of" docs/breakdown` finds nothing.

## 6. Final checks

- [x] 6.1 Verify that `./gradlew build` passes in `mobile/`, and that `openspec validate app-scaffolding-domain --strict` reports the change valid.
- [x] 6.2 Verify that `git status` lists no `local.properties`, no secret file and no build output among the files to commit.
- [ ] 6.3 After the user approves the commits and the push, verify on GitHub (`gh run list`, `gh run view`) that the mobile workflow's `android` and `ios` jobs pass on that push. If a job is cancelled because no runner was available, re-run it.

## Workflow follow-up

- Archive the change and sync `mobile/app-recipes` into the main specs after the user's review.
