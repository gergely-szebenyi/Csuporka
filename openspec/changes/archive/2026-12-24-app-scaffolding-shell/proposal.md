# Proposal

## Why

The app still shows the template's demo screen. It has no navigation, no dependency injection, no way to tell which environment it belongs to, and no place for Hungarian text. Every feature chunk builds its screens into this shell, and `app-api-client` needs the environment setting, so the shell comes before them. This is the second of the three changes that make up `app-scaffolding` (`app-scaffolding-build` D1).

## What Changes

- Add the navigation shell with three tabs, using JetBrains Navigation Compose with `@Serializable` routes (D2). The tabs are labelled Bevásárlás, Tervező and Profil, as in Figma, and Tervező is the start tab (D9). The tabs have labels and no icons (D10).
  - Below 600dp the tabs sit in a bottom bar, in the order Bevásárlás, Tervező, Profil.
  - From 600dp they sit in a navigation rail, in the order Tervező, Bevásárlás, Profil.
  - The material3-adaptive `NavigationSuiteScaffold` switches between the two. Both look like placeholders until `app-design-system` (D14).
- Give each tab its own back stack, kept when the user switches tabs. Tapping the active tab again goes to its root (D13). On Android, back at the root of Bevásárlás or Profil goes to Tervező, and the next back press leaves the app (D12).
- Add a placeholder screen per tab that shows the tab's name in the middle (D11).
- Delete the template's demo code: Greeting, Platform, the Compose logo and the three template tests (D15).
- Put all user-facing text into Compose string resources, with Hungarian in the default `values/` (D16).
- Start Koin on the platform side: in a new Android `Application` class, and from the Swift `App`'s `init()` through a shared `initKoin()`. For now Koin provides only the environment setting (D4, D5).
- Choose the environment at build time with the Gradle property `csuporka.environment`.
  - The values are `local`, `staging` and `production`, and the default is `local`. Any other value fails the build.
  - The property generates an `Environment` constant in the shared code (D6).
  - Xcode builds pass it from `CSUPORKA_ENVIRONMENT` in `Config.xcconfig` (D7).
  - The app does not show its environment (D8).
- Record MVI as the presentation pattern for the feature chunks (D3). Organize the code by feature: `.app`, `.config`, `.planner`, `.shopping`, `.profile` (D17).
- Add a Compose UI test of the shell in `commonTest`. It runs on the iOS simulator, and as an Android device test on an API 35 emulator in CI (D18).
- Add Navigation Compose, Koin, the material3-adaptive navigation suite and the kotlinx-serialization plugin to the shared catalog. Each one is at its latest stable release that works with Kotlin 2.5.0 and Compose Multiplatform 1.13.0 (D19).
- Update `mobile/AGENTS.md`, `mobile/README.md`, the `app-scaffolding` and `app-api-client` chunks and `OVERVIEW.md`. In the breakdown, the "Csupor" tab becomes Tervező (D20).

Nothing is breaking: the app has not been released, and no other build depends on `mobile/`.

## Capabilities

### New Capabilities

- `mobile/app-navigation`: how the user moves between the app's top-level areas. It covers the tabs, the start tab, the bottom bar and the rail, the tab state and back behavior, and what a tab shows until its feature arrives.
- `mobile/app-localization`: in which language the app shows its text, and that the text comes from string resources, so a translation can be added later.

### Modified Capabilities

- `mobile/mobile-build`:
  - adds how a build chooses its environment;
  - "App changes are checked automatically" now also runs the app's device tests on an Android emulator.

## Shared Specs

This change adds no `specs/contract/` requirement, changes none, and implements none. Its dependence on the contract is unchanged: `mobile/mobile-build`, "The app consumes the contract from source".

## Impact

- **Code**: `mobile/shared/src/` is rebuilt around the shell. New packages are `.app`, `.config`, `.planner`, `.shopping` and `.profile`. The demo files are deleted. `mobile/androidApp/` gets an `Application` class, registered in `AndroidManifest.xml`. `iosApp/iosApp/iOSApp.swift` calls `initKoin()`.
- **Resources**: `mobile/shared/src/commonMain/composeResources/values/strings.xml` is added. The `compose-multiplatform.xml` drawable is removed.
- **Build**: `mobile/shared/build.gradle.kts` gets the new dependencies, the serialization plugin and the generation of the environment constant. `mobile/androidApp/build.gradle.kts` gets Koin.
- **iOS project**: `Config.xcconfig` gains `CSUPORKA_ENVIRONMENT`. The Gradle build phase in `project.pbxproj` passes it on.
- **Shared catalog**: `gradle/libs.versions.toml` gains the new versions, libraries and plugin. A catalog change also starts the contract and backend workflows.
- **CI**: `.github/workflows/mobile.yml`'s Android job also runs the device tests on an emulator, which makes it several minutes longer.
- **Docs**: `mobile/AGENTS.md`, `mobile/README.md`, `docs/breakdown/chunks/03-app-scaffolding.md`, `docs/breakdown/chunks/05-app-api-client.md`, `docs/breakdown/OVERVIEW.md`.
