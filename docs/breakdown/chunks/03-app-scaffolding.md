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
Compose Multiplatform app for Android + iOS as its own Gradle build in `mobile/`, opened in Android Studio: module layout, architecture pattern, DI, navigation with the bottom bar (Shopping / Csupor / Profile) and placeholder screens, app-wide result/error types, the app's core domain models, CI build for both targets.

## In scope
- `mobile/` as a standalone Gradle build: `settings.gradle.kts` with `includeBuild("../contract")` and the shared version catalog; shared CMP module + Android and iOS shells (the Xcode project lives under `mobile/` too)
- Architecture pattern (state management, view models), DI
- Navigation with bottom bar: Shopping, Csupor (centre, home), Profile — placeholder screens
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

## Open questions for the deep-dive session
- Navigation library, state-management pattern (DI answered: Koin, `mobile/CLAUDE.md`)
- Minimum Android/iOS versions
- Localization approach (Hungarian/English?)
- Crash reporting
