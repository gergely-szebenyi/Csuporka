# App scaffolding & navigation shell

| | |
|---|---|
| ID | `app-scaffolding` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 1 |
| Depends on | none |
| Unlocks | `app-api-client`, `app-design-system` |

## Goal
Compose Multiplatform app for Android + iOS as its own Gradle build in `mobile/`, opened in Android Studio: module layout, architecture pattern, DI, navigation with the tabs Bevásárlás / Tervező / Profil and placeholder screens, app-wide result/error types, the app's core domain models, CI build for both targets.

## In scope
- `mobile/` as a standalone Gradle build: `settings.gradle.kts` with `includeBuild("../contract")` and the shared version catalog; shared CMP module + Android and iOS shells (the Xcode project lives under `mobile/` too)
- Architecture pattern (state management, view models), DI
- Navigation with the tabs Bevásárlás, Tervező (start tab) and Profil, in a bottom bar below 600dp and a rail from 600dp, with placeholder screens (`app-scaffolding-shell` D9, D14)
- Config mechanism for the environment (local, staging, production)
- App-wide result/error types
- Core domain models built from the domain specs in `openspec/specs/contract/`: user, household, recipe with category and unit keys, plan, shopping list with recipe and manual items
- CI build for Android and iOS

## Out of scope
- Visual design and components (`app-design-system`)
- HTTP client (`app-api-client`) and data sources (the `app-*-connect` chunks)

## Builds on
- The existing `mobile/` template project
- Domain specs in `openspec/specs/contract/`
- Repo layout and shared version catalog from `contract` (this chunk creates `mobile/` beside it; the contract dependency is wired once `contract/` exists)

## Provides
- Module structure, navigation shell and conventions every app chunk builds in
- The domain models every UI chunk builds on and every connect chunk maps onto

## Done when
- App launches on Android and iOS
- Bottom navigation switches between placeholder screens
- Domain models have unit tests
- CI builds both targets

## Decisions from the breakdown
- One shared CMP module for UI + logic; thin platform shells only for native SDKs
- No offline caching: no local database foundation
- Developed in Android Studio, opening `mobile/` only
- Gradle project name `Csuporka-mobile` (folder stays `mobile/`)
- Code package `com.prekogdevs.csuporka.mobile`; Android applicationId and iOS bundle ID `com.prekogdevs.csuporka` (store identity, cannot change after first release)
- The app's core domain models live here, so parallel UI chunks don't define them twice; UI chunks don't depend on `contract` (decided 2026-12-17)

## Changes
Split into three OpenSpec changes (decided 2026-12-23, `app-scaffolding-build` D1):
1. `app-scaffolding-build`: the template's `:shared` and `:androidApp` modules stay, with no `build-logic`; Gradle project `Csuporka-mobile`; packages and namespaces `com.prekogdevs.csuporka.mobile` and `com.prekogdevs.csuporka.mobile.android`; the versions move into the shared catalog under their keys, updated to the newest releases that work with Kotlin 2.5.0 (AGP 9.4.1, Gradle 9.9.3 as in the other builds); `includeBuild("../contract")` and the contract as a `commonMain` dependency of `:shared`; minimum Android 9 (API 28) and iOS 17.0; warnings as errors; the template's demo screen and tests stay; CI with an Android job on Linux and an iOS job on macOS that also builds the Xcode project, without Android device tests
2. `app-scaffolding-shell`: JetBrains Navigation Compose with `@Serializable` routes (D2); MVI as the presentation pattern for the feature chunks (D3); Koin started on the platform side, providing only the environment for now (D4, D5); the environment from the Gradle property `csuporka.environment` (`local`, `staging`, `production`, default `local`) and from `CSUPORKA_ENVIRONMENT` in Xcode (D6, D7); the tabs Bevásárlás, Tervező and Profil with labels only, in a bottom bar or a rail (D9, D10, D14); the demo code deleted (D15); Hungarian strings in `values/` (D16); a UI test on the iOS simulator and on an Android emulator in CI (D18)
3. `app-scaffolding-domain`: the shared domain code in `.domain` (D13); the app's own `Result` with `EmptyResult` and helpers, bounded by `DomainError` (D4, D5); `DataError` covering every contract error code and the connection failures, with `Validation(fieldErrors)` holding the app's `FieldError` (D6, D7); the models with only the `domain-*` spec fields, value-class IDs, no timestamps (D2, D10, D11); the app's own `Category` and `MeasurementUnit` with exhaustive mappings to the contract (D3), categories as a set in the enum's order (D12); `RecipeDraft` and its check through the contract's `validateRecipe` (D8, D9); the Hungarian category and unit labels as string resources (D14); AssertK and kotlinx-datetime in `:shared` (D15); unit tests on the Android host and the iOS simulator, the labels test as a `*ResourceTest` on an emulator and the iOS simulator (D16, D17)

## Open questions for the deep-dive session
- ~~Navigation library, state-management pattern~~ Answered: JetBrains Navigation Compose and MVI (`app-scaffolding-shell` D2, D3); DI is Koin (`mobile/CLAUDE.md`)
- ~~Minimum Android/iOS versions~~ Answered: Android 9 (API 28) and iOS 17.0 (`app-scaffolding-build` D5)
- ~~Localization approach (Hungarian/English?)~~ Answered: Hungarian only, every user-facing string from Compose string resources so a translation can be added later; the shell change sets up the mechanism (`app-scaffolding-build` D4)
- ~~Crash reporting~~ Answered: none before the first production release; the user sets it up after the app goes live (`app-scaffolding-build` D3)
