# Design

## Context

`app-scaffolding-build` left the template's demo app in place under the new names. The relevant parts today:

- **`:shared`** (`com.android.kotlin.multiplatform.library`) has `App.kt` with a button and an image, `Greeting`, `GreetingUtil`, `Platform` with its actuals, `MainViewController.kt`, the `compose-multiplatform.xml` drawable and three template tests. `commonTest` is compiled into both the Android host test run (`withHostTest`) and the Android device test run (`withDeviceTestBuilder { sourceSetTreeName = "test" }`, `AndroidJUnitRunner`).
- **`:androidApp`** has only `MainActivity`, which calls `App()`, plus its `@Preview`. The manifest has no `Application` class.
- **iOS**: `iOSApp.swift` shows `ContentView`, which wraps `MainViewControllerKt.MainViewController()`. The Debug and Release configurations take their settings from `iosApp/Configuration/Config.xcconfig` (`baseConfigurationReferenceRelativePath`). The Gradle build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode` from `mobile/`.
- **CI**: `mobile.yml`'s `android` job runs `:androidApp:assembleDebug :shared:testAndroidHostTest`; the `ios` job runs `:shared:iosSimulatorArm64Test` and `xcodebuild`.
- **Catalog**: the shared catalog already has `kotlinSerialization` (plugin) and `kotlinx-serialization-json`, from `contract/`.

See `proposal.md` for the motivation, and `specs/mobile/app-navigation`, `specs/mobile/app-localization` and `specs/mobile/mobile-build` for the requirements.

## Goals / Non-Goals

**Goals:**
- One navigation structure that every feature chunk extends by adding routes inside its own package, without touching the shell.
- One environment setting that `app-api-client` can read through Koin.
- Every navigation rule in the spec is covered by an automated test on both platforms, except the Android system back button (D25).

**Non-Goals:**
- Any theme, color or icon beyond Material 3's defaults (`app-design-system`).
- ViewModels: the placeholders have none (D5). MVI is applied by the first feature chunk (D3).
- Base URLs per environment (`app-api-client`).

## Decisions

### Catalog entries (D19, D22)

New entries in the `# Mobile` parts of `gradle/libs.versions.toml`. Versions are checked at the start of implementation: the latest stable release that works with Kotlin 2.5.0 and Compose Multiplatform 1.13.0, verified against each release's notes.

| Key (proposed) | Coordinates | Used by |
|---|---|---|
| `navigation-compose` | `org.jetbrains.androidx.navigation:navigation-compose` | `:shared` commonMain |
| `koin-bom` | `io.insert-koin:koin-bom` (platform) | `:shared`, `:androidApp` |
| `koin-core`, `koin-compose` | `io.insert-koin:koin-core`, `koin-compose` | `:shared` commonMain |
| `koin-android` | `io.insert-koin:koin-android` | `:androidApp` |
| `compose-material3-adaptiveNavigationSuite` | `org.jetbrains.compose.material3:material3-adaptive-navigation-suite` | `:shared` commonMain |
| `compose-material3-adaptive` | `org.jetbrains.compose.material3.adaptive:adaptive` (for `currentWindowAdaptiveInfo()`), only if the navigation suite does not bring it | `:shared` commonMain |
| `compose-uiTest` | `org.jetbrains.compose.ui:ui-test` | `:shared` commonTest |
| `androidx-compose-uiTestJunit4`, `androidx-compose-uiTestManifest` | `androidx.compose.ui:ui-test-junit4-android`, `ui-test-manifest` | `:shared` androidDeviceTest |

The existing `kotlinSerialization` plugin alias is applied to `:shared` for the `@Serializable` routes. The serialization runtime comes with Navigation Compose. The keys follow the catalog's existing style (`compose-*`, `androidx-*`).

### Packages (D17, D24)

```
com.prekogdevs.csuporka.mobile
├── app        App(), AppNavigation (NavHost + NavigationSuiteScaffold), TopLevelTab, initKoin(), appModules
├── config     Environment (enum), configModule; generated BuildEnvironment.kt
├── planner    PlannerGraph, PlannerRoute, NavGraphBuilder.plannerGraph(), PlannerPlaceholderScreen
├── shopping   ShoppingGraph, ShoppingRoute, NavGraphBuilder.shoppingGraph(), ShoppingPlaceholderScreen
├── profile    ProfileGraph, ProfileRoute, NavGraphBuilder.profileGraph(), ProfilePlaceholderScreen
└── resources  generated Res (packageOfResClass, D24)
```

`MainViewController.kt` stays in the root package because Swift refers to it as `MainViewControllerKt`. `:androidApp` keeps `MainActivity` and gains `CsuporkaApplication` in `com.prekogdevs.csuporka.mobile.android`.

Feature packages depend on nothing in `.app`. `.app` depends on each feature's graph function. A feature chunk adds its screens inside its own `xGraph()`.

### Navigation structure (D2, D9, D12, D13, D21, D25)

- **One `NavHost`, one nested graph per tab.** `startDestination = PlannerGraph`. Each tab is `navigation<XGraph>(startDestination = XRoute) { composable<XRoute> { XPlaceholderScreen() } }`. A tab's sub-screens later go inside its graph.
- **`TopLevelTab` enum**: `SHOPPING`, `PLANNER`, `PROFILE`. Each entry has its graph route object, its root route class and its label `StringResource`. Two order lists, `BAR_ORDER = [SHOPPING, PLANNER, PROFILE]` and `RAIL_ORDER = [PLANNER, SHOPPING, PROFILE]` (D14).
- **Selected tab**: the current back stack entry's `destination.hierarchy` contains the tab's graph route (`hasRoute(XGraph::class)`).
- **Selecting another tab**: `navigate(tab.graph) { popUpTo(graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }`. Each tab's stack is saved and restored, so the tab keeps its place (D13). Popping up to the start destination keeps Tervező's stack beneath any other tab. Back at the root of Bevásárlás or Profil therefore returns to Tervező, and back at Tervező's root leaves the app (D12), which is Navigation Compose's default.
- **Re-tapping the selected tab**: `popBackStack(tab.rootRoute, inclusive = false)`. At the root this changes nothing.
- **Configuration changes (D21)**: `rememberNavController()` saves its state through `rememberSaveable`. The `NavHost` sits in the scaffold's content slot, which does not move when the layout switches between bar and rail, so the stacks survive both a recreation and a resize.
- **Test seam (D25)**: `AppNavigation` takes the `NavHostController` and an optional `extraDestinations: NavGraphBuilder.() -> Unit` parameter, which `App()` leaves empty. Each graph function takes the same kind of builder for its own graph, so the test can put a `@Serializable` test-only sub-route inside the Tervező graph. Production code never passes one.

### Bar or rail (D14)

`NavigationSuiteScaffold(layoutType = …, navigationSuiteItems = { … })`:

- `layoutType` is computed by us, not by `NavigationSuiteScaffoldDefaults`: `NavigationRail` when `currentWindowAdaptiveInfo().windowSizeClass` is at least 600dp wide, `NavigationBar` otherwise. The library's default would also react to height and posture, which the spec does not ask for.
- The items are emitted in `RAIL_ORDER` or `BAR_ORDER` according to the computed `layoutType`, since the scaffold takes one item list (D14).
- Each `item(…)` gets `selected`, `onClick`, `label = { Text(stringResource(tab.label)) }` and an empty `icon = {}` (D10).
- `App()` wraps everything in Material 3's default `MaterialTheme`.

### Placeholder screens (D11, D16)

Each `XPlaceholderScreen` is a `Box(Modifier.fillMaxSize(), contentAlignment = Center)` with the tab's label from `stringResource`. It has no state and no ViewModel (D5).

### String resources (D16, D24)

- `shared/src/commonMain/composeResources/values/strings.xml` holds `tab_shopping` = Bevásárlás, `tab_planner` = Tervező, `tab_profile` = Profil. The tab labels and the placeholders share these strings.
- `compose.resources { packageOfResClass = "com.prekogdevs.csuporka.mobile.resources" }` in `shared/build.gradle.kts`. The class stays internal (the default), because only `:shared` uses it.
- The Android launcher name stays in `androidApp/src/main/res/values/strings.xml` (`app_name` = Csuporka), and the iOS one in `PRODUCT_NAME`. These are platform resources, not shared UI text.

### Environment (D6, D7, D8, D23)

- `config/Environment.kt`: `enum class Environment { LOCAL, STAGING, PRODUCTION }`.
- `shared/build.gradle.kts` registers a `generateBuildEnvironment` task that writes `build/generated/csuporka/commonMain/kotlin/com/prekogdevs/csuporka/mobile/config/BuildEnvironment.kt` with `internal val buildEnvironment: Environment = Environment.<VALUE>`.
  - The task's input is `providers.gradleProperty("csuporka.environment").orElse("local")`.
  - Unless the value is `local`, `staging` or `production`, the task fails with a message that names the three allowed values.
  - The output directory is added to `commonMain` with `kotlin.srcDir(task)`, so every compilation depends on the task.
  - Changing the property changes the task's input and regenerates the file. The provider-based input keeps the configuration cache valid.
- `config/ConfigModule.kt`: `val configModule = module { single<Environment> { buildEnvironment } }`.
- **Xcode (D7)**: `Config.xcconfig` gains `CSUPORKA_ENVIRONMENT=local`. The build phase script becomes `./gradlew :shared:embedAndSignAppleFrameworkForXcode -Pcsuporka.environment="$CSUPORKA_ENVIRONMENT"`. `xcodebuild … CSUPORKA_ENVIRONMENT=staging` overrides it, because command-line settings win over the xcconfig.
- Nothing reads the environment in the UI (D8).

### Koin (D4, D5)

- `app/Koin.kt`: `val appModules = listOf(configModule)` and `fun initKoin(config: KoinAppDeclaration? = null)`, which calls `startKoin { config?.invoke(this); modules(appModules) }`.
- **Android**: `CsuporkaApplication : Application` calls `initKoin { androidContext(this@CsuporkaApplication) }` in `onCreate()`, and the manifest registers it (`android:name=".CsuporkaApplication"`). `:androidApp` adds the Koin BOM and `koin-android`.
- **iOS**: `iOSApp` gets an `init()` that calls `KoinKt.doInitKoin(config: nil)`. Kotlin/Native renames a top-level function `initKoin` to `doInitKoin` for Swift, because `init` is reserved. The exact Swift signature is confirmed from the generated header during implementation.
- `App()` does not need Koin yet. `koin-compose` is added now for the feature chunks (D19). `koinViewModel()` lives in `koin-compose-viewmodel`, which the first feature chunk with a ViewModel adds.

### Demo code removal (D15)

The following are deleted: `Greeting.kt`, `GreetingUtil.kt`, `Platform.kt`, `Platform.android.kt`, `Platform.ios.kt`, `composeResources/drawable/compose-multiplatform.xml`, `SharedCommonTest.kt`, `SharedLogicAndroidHostTest.kt` and `SharedLogicIOSTest.kt`. `App.kt` moves to `.app` and is rewritten. `MainActivity`'s `@Preview` stays and now previews the shell.

### Tests (D18, D22, D23, D25)

- **`app/AppNavigationUiTest`** (commonTest, `androidx.compose.ui.test.v2.runComposeUiTest`; the v1 function is deprecated in 1.13.0) runs on the iOS simulator and as an Android device test. Cases:
  - start on Tervező;
  - switching to each tab shows its placeholder;
  - the bar order below 600dp and the rail order from 600dp, with the window size set by the test;
  - re-tapping the selected tab at its root changes nothing;
  - with the test-only sub-route opened in Tervező:
    - re-tapping Tervező returns to its root;
    - switching to Profil and back shows the sub-route again;
    - back from Profil's root (`navController.popBackStack()`, the action the system back button triggers) selects Tervező.
- **`app/AppNavigationRestorationUiTest`** (androidDeviceTest only, D25): state restoration (`StateRestorationTester`) keeps the selected tab and the open sub-route. Compose Multiplatform 1.13.0 does not implement `StateRestorationTester` on iOS. The shell, the window-size override and the test sub-route are shared with `AppNavigationUiTest` through `app/AppNavigationTestSupport.kt` in commonTest.
- The tests find the selected tab with the `isSelected()` matcher, and the placeholder text with a matcher that excludes the tab items, because both show the same label. Test names contain no spaces (`kmp-ui-testing`).
- **`app/KoinModulesTest`** (commonTest, runs everywhere, including the Android host): `startKoin { modules(appModules) }` resolves `Environment` to `LOCAL`; `stopKoin()` in `@AfterTest`.
- **Host exclusion**: `tasks.withType<Test>().configureEach { filter { excludeTestsMatching("*UiTest"); isFailOnNoMatchingTests = false } }` in `shared/build.gradle.kts`. Only JVM host test tasks are `Test` tasks.
- **By hand**: the Android system back button on the emulator; rotation on the iOS simulator keeps the selected tab; a build with `-Pcsuporka.environment=prod` fails with the allowed values; the app launches on Android and iOS.

### CI (D18)

The `android` job gains a step after the existing one. It enables KVM on the Ubuntu runner, then uses `reactivecircus/android-emulator-runner` (latest major) with `api-level: 35`, `arch: x86_64` and a Google APIs target, and runs `./gradlew :shared:connectedAndroidDeviceTest` from `mobile/`. The `ios` job is unchanged: `iosSimulatorArm64Test` already runs commonTest, including the UI test.

### Documentation (D20)

- `mobile/AGENTS.md` §3:
  - navigation and presentation pattern move from "Still open" to decided;
  - "Current state" describes the shell, the packages, Koin and the environment;
  - the `kmp-navigation` skill's `:composeApp` wiring is noted as replaced by `.app`.
- `mobile/AGENTS.md` §7 gets the environment property and the device test command, and its CI paragraph mentions the emulator.
- `mobile/README.md` gets how to choose the environment (`-P`, `gradle.properties`, `CSUPORKA_ENVIRONMENT`).
- The chunk files and `OVERVIEW.md` replace the "Csupor" tab with Tervező, name the shell change, and answer the open questions.

## Risks / Trade-offs

- [The navigation suite's `item(icon = {})` may still reserve space for an icon, which shifts the labels] → Accepted for a placeholder look; `app-design-system` replaces the bar and rail.
- [The tests assume a `local` build. A developer who sets `csuporka.environment` in `~/.gradle/gradle.properties` makes `KoinModulesTest` fail] → The README says to pass it with `-P` for one build, and the test's failure message names the environment it found.
- [The emulator adds several minutes to every `android` job, and emulator boots can be flaky] → `android-emulator-runner` waits for boot. If it gets flaky, CI caching of the AVD snapshot is a later improvement.
- [macOS runners were short of capacity on 2026-12-23, and the `ios` job was cancelled twice without running] → Not caused by this change; the job is re-run when that happens.
- [The test seam (`extraDestinations`) is a production parameter used only by tests] → It defaults to empty, and it is the smallest way to get a sub-screen without inventing a real screen.
- [`NavigationSuiteScaffold` and adaptive APIs differ between versions] → The design names the behavior, not the exact signatures. Signatures are checked against the versions picked at the start of implementation.

## Migration Plan

Nothing to migrate: the app is unreleased. Existing debug installs are replaced on the next run. Rollback is reverting the commits.
