# Decisions: app-scaffolding-shell

Chunk: app-scaffolding
Confirmed by the user on 2026-12-23.

## Summary

This change is the second of three that make up the `app-scaffolding` chunk (`app-scaffolding-build` D1). It replaces the template's demo screen with the app's navigation shell. There are three tabs: Bevásárlás, Tervező (the start tab) and Profil. Phones show them in a bottom bar. Windows 600dp or wider show a navigation rail. Each tab shows a placeholder screen. The change also sets up Koin, the MVI convention, an environment setting chosen at build time, and Hungarian string resources. It adds a Compose UI test that CI also runs on an Android emulator.

## Decisions

### D1: Change name

- **Question**: What is this change called?
- **Decision**: `app-scaffolding-shell`.
- **Alternatives**: `app-navigation-shell`.
- **Why**: not given; the name starts with the chunk id, like `app-scaffolding-build`.
- **Depends on**: none

### D2: Navigation library

- **Question**: Which navigation library does the shared code use?
- **Decision**: JetBrains Navigation Compose (`org.jetbrains.androidx.navigation:navigation-compose`), with `@Serializable` route objects.
- **Alternatives**: Navigation 3 (stable on Android, but its multiplatform artifact was still an alpha in the last Compose Multiplatform changelog); Voyager or Decompose.
- **Why**: not given; the recommended option is mature, type-safe, supports a back stack per tab, and matches the `kmp-navigation` skill.
- **Depends on**: none

### D3: Presentation pattern

- **Question**: Which presentation pattern do screens follow?
- **Decision**: MVI. Each screen has one ViewModel, one immutable State exposed as a `StateFlow`, one sealed Action type that every user action goes through (`onAction`), and optional one-time Events. Each screen is split into a Root and a Screen composable, as in the `kmp-presentation-mvi` skill. It is a convention for the feature chunks. This change has no screen that needs it (D5).
- **Alternatives**: MVVM with plain function calls; MVI without Events, with one-time effects kept in the State.
- **Why**: not given; the recommended option is uniform across screens and easy to test.
- **Depends on**: none

### D4: Where Koin starts

- **Question**: Where is Koin started?
- **Decision**: On the platform side. On Android it starts in the app's own `Application` class. On iOS the Swift `App`'s `init()` calls a shared `initKoin()` function.
- **Alternatives**: Inside the shared `App()` composable (`KoinApplication` / `KoinMultiplatformApplication`).
- **Why**: not given; Koin is then available before any UI exists, for example for a later push notification, as in the `kmp-di-koin` skill.
- **Depends on**: none

### D5: What Koin provides in this change

- **Question**: What goes into Koin now, and do the placeholder screens get ViewModels?
- **Decision**: One Koin module that provides the environment setting (D6). The placeholder screens have no ViewModel.
- **Alternatives**: A small MVI ViewModel per placeholder screen, injected with `koinViewModel()`.
- **Why**: not given; a placeholder ViewModel would hold nothing real.
- **Depends on**: D3, D4, D6

### D6: Choosing the environment

- **Question**: How does a build choose its environment (local, staging, production)?
- **Decision**: The Gradle property `csuporka.environment` chooses it. Its values are `local`, `staging` and `production`, and the default is `local`. Any other value fails the build. At build time the property generates a Kotlin constant in `commonMain`, of an `Environment` enum with `LOCAL`, `STAGING` and `PRODUCTION`. No extra library is used. Android and iOS read the same constant. The base URLs for each environment come with `app-api-client`.
- **Alternatives**:
  - Android product flavors and iOS build configurations, one per environment.
  - A runtime switch in debug builds.
  - The property named `csuporka.env`, with the values `local`, `staging` and `prod`.
  - `production` as the default.
- **Why**: not given; the recommended option uses one setting for both platforms, and its values follow the backend profiles.
- **Depends on**: none

### D7: The environment in Xcode builds

- **Question**: Where does an Xcode build of the iOS app get `csuporka.environment` from?
- **Decision**: From the setting `CSUPORKA_ENVIRONMENT` in the existing `iosApp/Configuration/Config.xcconfig`, which defaults to `local`. The build phase passes it to Gradle as `-Pcsuporka.environment`. It can be overridden on the `xcodebuild` command line.
- **Alternatives**: Xcode passes nothing, and Gradle reads the property from its usual places (`gradle.properties`, `~/.gradle/gradle.properties`, an `ORG_GRADLE_PROJECT_` environment variable).
- **Why**: not given; the setting lives in one place and is visible in Xcode.
- **Depends on**: D6

### D8: Showing the environment

- **Question**: Does the app show which environment a build belongs to?
- **Decision**: No. The app shows no environment label anywhere.
- **Alternatives**: A small "LOCAL" or "STAGING" label in non-production builds.
- **Why**: not given; such a label would be a new UI element and new text that Figma does not have.
- **Depends on**: D6

### D9: Tab names

- **Question**: The breakdown names the middle, start tab "Csupor". Figma labels it "Tervező". Phones show the tabs in the order Bevásárlás, Tervező, Profil, and the Csupor (a small pot) is the middle tab's icon. What are the tabs' labels and code names?
- **Decision**: As in Figma. The labels are Bevásárlás, Tervező and Profil. The code names are Shopping, Planner and Profile, which match the Figma layer names Shop, Planner and Profile. The Tervező tab is the start tab. In the breakdown, the "Csupor" tab becomes Tervező. "Csupor" remains only the name of the middle tab's icon.
- **Alternatives**:
  - Figma's labels on screen, with the code name Csupor kept.
  - The label "Csupor", with Figma changed by the user.
- **Why**: not given; Figma is the source of truth for the UI (`mobile/AGENTS.md` §4).
- **Depends on**: none

### D10: Tab icons

- **Question**: Do the tabs get icons in this change?
- **Decision**: No, the tabs show labels only. The final icons and the highlighted Csupor tab come with `app-design-system`.
- **Alternatives**: Icons exported from Figma now; Material icons as temporary placeholders.
- **Why**: not given; no icon is invented, and no icon library is needed.
- **Depends on**: D9

### D11: Placeholder screens

- **Question**: What do the three placeholder screens show until the feature chunks replace them?
- **Decision**: Each screen shows its own tab's name in the middle of the screen, from the string resources.
- **Alternatives**: An empty screen; the tab name with a short "Hamarosan" ("coming soon") text.
- **Why**: not given; the screen shows that switching works, and the UI test can check it.
- **Depends on**: D9

### D12: Android back button at a tab's root

- **Question**: On Android, what does the system back button do at the root of the Bevásárlás or Profil tab?
- **Decision**: The first back press goes to the Tervező tab. The next one leaves the app. iOS has no system back button.
- **Alternatives**: Leave the app at once from any tab's root.
- **Why**: not given; this is the Material guidance, and Navigation Compose's default behavior when Tervező is the start destination.
- **Depends on**: D2, D9

### D13: Tab state

- **Question**: What happens when the user switches tabs and comes back?
- **Decision**: Each tab has its own back stack, which stays as it was when the user comes back, including the scroll position and any open sub-screen. Tapping the active tab again goes to that tab's root.
- **Alternatives**: Keep the tab's state but do nothing when the active tab is tapped again; always start a tab at its root.
- **Why**: not given; Material and the iOS tab bar work this way. This is the convention for every feature chunk.
- **Depends on**: D2

### D14: Wide windows

- **Question**: Figma shows a navigation rail on the left on the tablet (820 × 1180), with the tabs in the order Tervező, Bevásárlás, Profil. What does this change do on wide windows?
- **Decision**: The app chooses the layout by window width:
  - Below 600dp the bottom bar shows Bevásárlás, Tervező, Profil.
  - From 600dp the navigation rail shows Tervező, Bevásárlás, Profil.
  - The JetBrains material3-adaptive `NavigationSuiteScaffold` switches between the bar and the rail. The tab order must follow the layout type it picks, because it takes a single item list.
  - The look of both is a placeholder. The final look comes with `app-design-system`.
- **Alternatives**:
  - A switch of our own, with NavigationBar or NavigationRail chosen by the measured width, and no extra library.
  - A rail only from 840dp.
  - A bottom bar everywhere in this change.
- **Why**: not given; 600dp is the Material "medium" width class, and the 820dp tablet falls into it.
- **Depends on**: D9

### D15: The template's demo code

- **Question**: What happens to the template's demo code: Greeting, the Platform expect/actual, the `compose-multiplatform.xml` image and the three template tests?
- **Decision**: All of it is deleted. The new shell and its tests replace it.
- **Alternatives**: Keep the Platform expect/actual and delete the rest.
- **Why**: not given.
- **Depends on**: none

### D16: Layout of the string resources

- **Question**: How are the Compose string resources laid out?
- **Decision**: The Hungarian text goes into the default `composeResources/values/strings.xml`. A later English translation would go into `values-en/`. There is no other translation, so devices in every language show Hungarian.
- **Alternatives**: English in `values/` and Hungarian in `values-hu/`.
- **Why**: not given; it follows `app-scaffolding-build` D4: Hungarian only, with translation left open.
- **Depends on**: none

### D17: Packages

- **Question**: How is the code in `:shared` divided under `com.prekogdevs.csuporka.mobile`?
- **Decision**: By feature. Each feature chunk writes into its own package:
  - `.app` holds `App()`, the navigation and the Koin start.
  - `.config` holds `Environment`.
  - `.planner`, `.shopping` and `.profile` hold the placeholder screens.
- **Alternatives**: By layer: `.ui`, `.navigation`, `.di`, `.config`.
- **Why**: not given.
- **Depends on**: D9

### D18: Tests and the Android emulator in CI

- **Question**: Which tests does this change add, and where do they run?
- **Decision**: One Compose UI test in `commonTest` (`runComposeUiTest`). It checks three things: the app starts on Tervező, the tabs switch the screen, and tapping the active tab again goes to its root. It runs on the iOS simulator and as an Android device test. CI runs the device test on an API 35 x86_64 emulator, started with the `reactivecircus/android-emulator-runner` GitHub Action on the Ubuntu runner. This settles the deferred item of `app-scaffolding-build` D18.
- **Alternatives**:
  - The same UI test without an emulator in CI.
  - Unit tests only.
  - An API 28 emulator.
  - A Gradle Managed Device.
- **Why**: not given; API 35 matches the local `Pixel_8` AVD.
- **Depends on**: D11, D13

### D19: Versions of the new libraries

- **Question**: Which versions do the new libraries get?
- **Decision**: The new libraries are Navigation Compose, the Koin BOM with `koin-core`, `koin-compose` and `koin-android`, the material3-adaptive navigation suite, and the kotlinx-serialization Gradle plugin for the routes. Each one goes into the shared catalog at its latest stable release that works with Kotlin 2.5.0 and Compose Multiplatform 1.13.0. The versions are checked at the start of implementation.
- **Alternatives**: none offered; this follows `app-scaffolding-build` D17.
- **Why**: not given.
- **Depends on**: D2, D4, D14

### D20: Documentation

- **Question**: Which documents does this change update?
- **Decision**:
  - `mobile/AGENTS.md`: navigation and presentation pattern settled, the current state, the packages, the environment property, the emulator in CI.
  - `mobile/README.md`: how to choose the environment.
  - The `app-scaffolding` chunk and `OVERVIEW.md`: the middle tab is Tervező instead of Csupor, the shell change's name, and the questions now answered.
  - The `app-api-client` chunk: its question on how the environment is selected per build is answered by D6 and D7.
- **Alternatives**: Only the `mobile/` documents.
- **Why**: not given.
- **Depends on**: D2, D3, D6, D7, D9, D18

### D21: Tab state across configuration changes

- **Question**: Does the selected tab, and each tab's place, survive a rotation, a recreation by the system, or a window crossing 600dp (bar ↔ rail)?
- **Decision**: Yes. After any of these, the same tab stays selected and each tab stays where it was.
- **Alternatives**: No requirement; the behavior follows the library's default.
- **Why**: not given; Navigation Compose behaves this way by default, and the UI test can check it.
- **Depends on**: D13, D14
- Decided 2026-12-23, while writing the specs.

### D22: Test libraries and keeping UI tests off the host JVM

- **Question**: The UI test of D18 needs test libraries that D19 does not list. `commonTest` also runs in the Android host test run on the JVM, where Compose UI tests do not work. How is this handled?
- **Decision**: As the `kmp-ui-testing` skill shows:
  - `commonTest` gets `org.jetbrains.compose.ui:ui-test`.
  - `androidDeviceTest` gets `androidx.compose.ui:ui-test-junit4-android` and `androidx.compose.ui:ui-test-manifest`.
  - UI test classes are named `*UiTest`, and the host test tasks exclude that pattern.
  - Assertions use `kotlin.test` and the Compose test API. No AssertK.
- **Alternatives**:
  - The same with AssertK.
  - Turning off the Android host tests and dropping them from CI.
- **Why**: not given.
- **Depends on**: D18, D19
- Decided 2026-12-23, while writing the specs.

### D23: Unit test of the environment

- **Question**: Is the environment covered by a test too? D18 names only the UI test.
- **Decision**: Yes. A unit test in `commonTest` starts Koin with the app's modules and checks that the environment resolves to `LOCAL`, the default of a test build. The build failure on an unknown value is checked by hand during implementation. Its message names the allowed values.
- **Alternatives**: No unit test; only the UI test, the app's launch and a check by hand.
- **Why**: not given.
- **Depends on**: D5, D6, D18
- Decided 2026-12-23, while writing the specs.

### D24: Package of the generated resource class

- **Question**: Which package does the generated string resource class `Res` get?
- **Decision**: `com.prekogdevs.csuporka.mobile.resources`, set explicitly in the Compose resources configuration.
- **Alternatives**: The generated default, `csuporka_mobile.shared.generated.resources`, which comes from the project name.
- **Why**: not given; the class stays under the code package, and its package does not change if the project is renamed. The `app-scaffolding-build` design left this choice to this change.
- **Depends on**: D16, D17
- Decided 2026-12-23, while writing the design.

### D25: Testing behavior that needs a sub-screen or the back action

- **Question**: The placeholder screens have no sub-screen and no scrolling. Some navigation rules can't be exercised on them: re-tapping from a sub-screen, keeping a tab's place, and back to Tervező. How are these tested?
- **Decision**: The shell is built so that the UI test can add a sub-screen, which exists only in the test, to a tab. The UI test then checks re-tapping from a sub-screen, keeping a tab's place, and back to Tervező through the navigation's own back action, on both platforms. A state-restoration test checks the configuration change (D21) as an Android device test only; on iOS the configuration change is checked by hand. The Android system back button is checked by hand on the emulator.
- **Alternatives**:
  - Test only what the placeholders allow, and leave the sub-screen cases to the first feature chunk that has one.
  - The first option plus an Android device test that presses the system back button with Espresso, which needs `espresso-core`.
- **Why**: not given.
- **Depends on**: D12, D13, D18, D21
- Decided 2026-12-23, while writing the design.
- Changed 2026-12-24, during implementation: the state-restoration test runs only as an Android device test. Compose Multiplatform 1.13.0 does not implement `StateRestorationTester` on iOS (it throws `NotImplementedError`), and an iOS rotation does not recreate the screen. Chosen by the user.

## Facts

- The breakdown names the bottom bar tabs Shopping, Csupor (centre, home) and Profile — source: `docs/breakdown/OVERVIEW.md`, `docs/breakdown/chunks/03-app-scaffolding.md`.
- Figma's phone frames have a "Bottom Nav" with the layers Shop, Planner and Profile, labelled Bevásárlás, Tervező and Profil, with Tervező highlighted in the middle under a pot icon. The tablet frame (820 × 1180) has a "Nav Rail" with Planner, Shop and Profile from top to bottom — source: Figma file `ZB9EzZ2wRAPHZXDgsdxIOK`, page "2 · Tervező", nodes `23:264` and `60:5097` (read only).
- The tablet planner frame shows the planner and the shopping list side by side — source: the same Figma page, node `60:5094`.
- The shared module currently holds the template's `App.kt`, `Greeting.kt`, `GreetingUtil.kt`, `Platform*.kt`, `MainViewController.kt`, the `compose-multiplatform.xml` drawable and three template tests — source: `mobile/shared/src/`.
- The iOS app has a configuration file `iosApp/Configuration/Config.xcconfig` — source: `mobile/iosApp/`.
- The backend's profiles are `local`, `staging` and `prod` — source: `openspec/specs/backend/backend-runtime`.
- Koin's latest stable release is 4.2.2, and its libraries share one version through `io.insert-koin:koin-bom` — source: insert-koin.io Gradle setup page (web search, 2026-12-23). The exact versions are checked again at implementation (D19).
- Compose Multiplatform supports Navigation 3 on every target since 1.10.0. The JetBrains `navigation3` artifacts were at `1.2.0-alpha02` in the 1.12.0 changelog — source: JetBrains blog "Compose Multiplatform 1.10.0" and the compose-jb CHANGELOG (web search, 2026-12-23).
- The machine's Android emulator is the `Pixel_8` AVD on API 35 — source: `app-scaffolding-build` task 3.4.

## Out of scope

- The tablet's two-pane layouts, such as the planner and the shopping list side by side: the feature chunks.
- The final look of the bar and the rail, the icons, the highlighted Csupor tab and the theme: `app-design-system`.
- Base URLs per environment, timeouts, and cleartext HTTP to the local backend: `app-api-client`.
- App-wide result and error types, and the core domain models: the third `app-scaffolding` change.
- Not applicable:
  - validation and error codes;
  - loading, empty and failed states;
  - households, dates and data lifecycle;
  - changes to the contract.

## Deferred

None.
