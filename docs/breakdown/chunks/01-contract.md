# Repo layout & shared API contract

| | |
|---|---|
| ID | `contract` |
| Area | API Contract (shared Kotlin) |
| Size | M |
| Wave | 1 |
| Depends on | none |
| Unlocks | `app-api-client`, `be-common` |

## Goal
Sets up the monorepo layout and creates the shared Kotlin Multiplatform contract as its own Gradle build: DTOs, endpoint definitions, error model and auth payloads for every domain (auth, recipes, planner, shopping, households, notifications, account).

## In scope
- Repo layout: three sibling Gradle builds, `contract/`, `backend/` and `mobile/`, with no root build. This chunk creates only `contract/`
- Shared version catalog at `gradle/libs.versions.toml`, imported by every build (`versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }`)
- Repo-level files: `.gitignore`, README describing the layout and which IDE opens which folder
- `contract/` as a standalone Gradle build containing the shared KMP module (JVM and iOS targets; no Android target) with request/response DTOs for all domains
- Endpoint definitions (paths, methods) and a common error model
- Auth payloads: provider ID-token login, token pair, refresh, logout
- Domain shapes: recipe (name, description, ingredients, categories), plan days, shopping list + items, household + invite, notification prefs + device token, account deletion

## Out of scope
- Server implementation (`be-*` chunks)
- Client HTTP code (`app-api-client`, the `app-*-connect` chunks)

## Builds on
- Nothing — greenfield root chunk

## Provides
- The single source of truth for every client↔backend interaction
- A `contract/` build that `backend/` and `mobile/` include with `includeBuild("../contract")`, and the shared version catalog they import

## Done when
- `contract/` builds on its own (`./gradlew build` inside it) for JVM and iOS, with no Android Gradle plugin
- Every in-scope feature from the brief maps to contract types/endpoints
- Serialization round-trip tests pass

## Decisions from the breakdown
- Shared Kotlin module in a monorepo instead of OpenAPI + codegen: all-Kotlin stack, compiler-checked contract
- Package `com.prekogdevs.csuporka.contract` (each build has its own sub-package of `com.prekogdevs.csuporka`, so contract classes are never mixed into backend or mobile packages)
- Separate Gradle builds joined as a composite build, not one multi-module build, so the backend can be developed in IntelliJ IDEA and the app in Android Studio, each opening only its own folder. This also keeps the Android Gradle plugin out of the backend build
- Contract targets JVM + iOS only, no Android target: the Android app consumes the JVM variant, so `contract/` never needs the Android Gradle plugin and opens cleanly in IntelliJ IDEA
- REST-style API; no real-time channel (refresh on demand)
- Ownership: data is owned by a household; every user has one (implicit personal household when solo)

## Open questions for the deep-dive session
- Serialization library (left open for the contract code change)
- ~~Versioning strategy~~ Answered: no version until the MVP, every endpoint under `/api` (`openspec/specs/contract/api-conventions`, "Endpoints share a base path")
- ~~Date/time representation for the 7-day window~~ Answered: UTC timestamps with milliseconds, calendar days and times of day in Budapest time (`openspec/specs/contract/api-conventions`, "Timestamps are UTC with milliseconds" and "Calendar days and times of day are in Budapest time"; timezone: `openspec/specs/contract/domain-plan`, "Today is decided in Budapest time")
- ~~Pagination shape for backwards planner history~~ Answered: lists come whole, the plan is requested by date range; the longest range stays with `be-planner` (`openspec/specs/contract/api-conventions`, "Lists are returned whole")
- ~~Error code catalogue~~ Answered: `openspec/specs/contract/api-errors`
- Whether variety chips are computed client- or server-side (category representation answered: fixed set of six, stored as keys, `openspec/specs/contract/domain-recipe`, "Categories are a fixed set")
- Shopping list regeneration semantics (replace vs. merge with checked items)
