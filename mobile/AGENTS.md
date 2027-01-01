# Csuporka mobile – agent instructions

Compose Multiplatform app for Csuporka, a household meal-planning app, on Android and iOS.
Project context: `../docs/breakdown/OVERVIEW.md` and the chunk files in `../docs/breakdown/chunks/`
(the mobile chunks are the `app-*` ones). UI: the Figma file (see §4).

## 1. Decisions: never assume, always ask

These rules come before everything else in this file and in every skill.

- **Never make an assumption about a decision.** If a requirement, a name, a value or a behavior
  is not specified by me, by this file, by the chunk docs or by Figma, stop and ask. Don't fill the
  gap with a "sensible default".
- **Never make a product decision I have not clarified.** This includes anything a user can see or
  feel: screens and their content, copy and wording, colors, sizes and spacing that aren't in Figma,
  icons, animations and transitions, navigation and back behavior, loading / empty / error states,
  validation rules and messages, default values, sorting, what happens on edge cases, permissions
  prompts, and anything in scope or out of scope.
- **Never make a technical decision I have not clarified** either: libraries, module layout,
  architecture patterns, public API shapes, configuration names and values, minimum OS versions.
- **Propose, don't override.** If an alternative to something I've decided makes more sense,
  say so with a short reason and the trade-off, then let me decide. Until I do, follow my decision.
- **Skills are guidance, not decisions.** The skills come from another project. Their example names,
  module layouts and libraries are illustrations. Never copy them as project decisions. Where a skill
  and this file disagree, this file wins. Where a skill offers several options, ask which one.
- Batch open questions, so I can answer them in one go instead of one by one.

## 2. Tech stack

- **Kotlin Multiplatform**, targets **Android** and **iOS**
- **Compose Multiplatform**: the UI is shared and written in Kotlin in `commonMain`. Platform code
  (`androidMain`, `iosMain`, the `androidApp` shell, the `iosApp` Xcode project) is only for what
  can't be shared, e.g. native SDKs. No SwiftUI or Android-only UI unless I decide otherwise.
- **Koin** for dependency injection
- **Ktor** client for networking
- Request and response types come from the shared KMP **`contract/`** build (see §5)
- Gradle Kotlin DSL with a version catalog

Any library beyond these (navigation, serialization, image loading, settings storage, logging,
crash reporting, testing libraries, …) is a decision. Propose it and ask before adding it.

## 3. Project structure

- **Decided in the breakdown:**
  - One shared Compose Multiplatform module for UI and logic, plus thin Android and iOS shells.
  - No offline caching and no local database: every screen fetches from the backend.
  - Code package `com.prekogdevs.csuporka.mobile`; Android applicationId and iOS bundle ID
    `com.prekogdevs.csuporka` (store identity, can't change after the first release).
  - `mobile/` is one of three sibling builds (`contract/`, `backend/`, `mobile/`). It includes
    `../contract` as a composite build, and library versions belong in the shared catalog
    `../gradle/libs.versions.toml`.
- **Decided in `app-scaffolding`** (decisions of the `app-scaffolding-build` OpenSpec change):
  - Minimum Android 9 (API 28) and iOS 17.0.
  - All user-facing text is Hungarian only, and comes from Compose string resources, never from
    code, so a translation can be added later. The shell change sets up the mechanism.
  - No crash reporting before the first production release.
  - No `build-logic` convention plugins: the build has one shared module and two thin shells.
  - Kotlin compiler warnings fail the build (`allWarningsAsErrors`) in both modules.
- **Decided in `app-scaffolding-shell`** (decisions of that OpenSpec change):
  - Navigation: JetBrains Navigation Compose with `@Serializable` routes. One `NavHost` with a
    nested graph per tab; each feature adds its screens inside its own `xGraph()` function.
  - Presentation: MVI with State, Action and Event, and the Root/Screen split
    (`kmp-presentation-mvi`). The first feature chunk applies it; the first placeholders had no
    ViewModel.
  - Tabs Bevásárlás, Tervező and Profil, Tervező first. A bottom bar below 600dp, a navigation
    rail from 600dp; `app-design-system` gives them the Figma look.
  - Koin starts on the platform side: `CsuporkaApplication` on Android, `iOSApp.init()` on iOS,
    both through the shared `initKoin()`. `appModules` in `.app` lists every module.
  - The build's environment (`local`, `staging`, `production`) comes from the Gradle property
    `csuporka.environment`, default `local`, and reaches the code as the `Environment` constant
    in `.config`. The app does not show it.
  - Packages by feature: `.app`, `.config`, `.planner`, `.shopping`, `.profile`; the generated
    `Res` class is in `.resources`. Hungarian strings are in `composeResources/values/`; a
    translation would go into `values-<language>/`.
- **Decided in `app-scaffolding-domain`** (decisions of that OpenSpec change):
  - The shared domain code is in `.domain`, one sub-package per area: `.domain.result`,
    `.domain.user`, `.domain.household`, `.domain.recipe`, `.domain.plan`, `.domain.shopping`.
    UI code builds on these types and never imports the contract.
  - `Result<D, E>` with `Success` and `Error`, `EmptyResult<E>`, and the helpers `map`,
    `onSuccess`, `onFailure`, `asEmptyResult`. Errors implement `DomainError`. Outside
    `.domain.result`, import `Result` explicitly; that also hides `kotlin.Result`.
  - `DataError` is the app-wide error: one case per group of contract error codes, plus
    `NoConnection`, `Timeout` and `Validation(fieldErrors)`. Each case's KDoc names its codes;
    `app-api-client` maps onto it. Field errors are the app's `FieldError` with the contract's
    path, code, min and max.
  - The models hold only the fields of the `domain-*` specs, with no timestamps and no checks of
    their own. IDs are value classes around `Uuid` (`RecipeId`, …). A screen that needs another
    field adds it in its own chunk.
  - The app has its own `Category` and `MeasurementUnit` enums with the contract's keys and order,
    mapped by exhaustive `when`s in `.domain.recipe`. A recipe holds its categories as a `Set`,
    shown and sent in the enum's order (`categories.sorted()`).
  - A recipe is checked with `RecipeDraft.validate()` in `.domain.recipe`, which runs the
    contract's `validateRecipe` and gives `DataError.Validation`, as a 400 response does.
  - The Hungarian labels of the categories and units are the string resources `category_*` and
    `unit_*`, reached through `Category.label` and `MeasurementUnit.label`.
- **Decided in `app-design-system`** (decisions of that OpenSpec change):
  - The Figma file is the whole look. The design system is in `.designsystem`: `.theme` (tokens,
    fonts, `CsuporkaTheme`), `.icon` (`CsuporkaIcons`) and `.component`. Components are named with
    the `App` prefix (`AppButton`) and are `internal`.
  - `CsuporkaTheme` holds the Figma variables as Kotlin tokens (`CsuporkaTheme.colors.honey`,
    `.typography`, `.spacing`, …) and maps Material 3's color scheme and typography from them.
    Components read the tokens; hex values exist only in `Colors.kt`.
  - Light and dark follow the system setting, with no in-app switch. Below 380dp the small-phone
    sizes apply (`CsuporkaTheme.sizeVariant`). Text follows the system text size with no limit,
    and rows grow with it; only the nav labels shrink to fit their tab. Reduced motion comes from
    the system setting (`LocalReducedMotion`).
  - Fonts are the five static TTFs in `composeResources/font`; icons, illustrations and the logo
    are vector drawables in `composeResources/drawable`, reached through `CsuporkaIcons`.
  - A component belongs in the design system when the app frame or two features use it;
    otherwise it is built in its feature chunk. Components are shown only through `@Preview`s in
    light and dark; there is no showcase screen. Interactive behavior has `*UiTest`s; there are
    no screenshot tests.
  - `App()` draws the background under the whole window, edge to edge; screens draw no background of
    their own. The Bottom Nav and the Nav Rail take their own system-bar insets, and
    `AppNavigation` pads the screens on the other edges.
- **Decided in `app-api-client`** (decisions of that OpenSpec change):
  - The HTTP pipeline is in `.network`: Ktor with OkHttp on Android and Darwin on iOS. Data sources
    call `ApiClient` (`get`, `post`, `put`, `delete`) with a path from the contract's path objects
    and get a `Result<T, DataError>`; they never see an exception, a status or a `ProblemDto`.
  - The contract's error code decides the `DataError`, never the HTTP status; a body that is not a
    readable problem is `Server` for a 5xx and `Unexpected` otherwise. Timeouts are `Timeout`, other
    network failures `NoConnection`.
  - Timeouts: 10 s to connect (Android only), 30 s between packets, 30 s for the whole request. No
    retry plugin, no redirects, no HTTP logging. Don't add any of them.
  - Base URLs are in `BaseUrl.kt`. `local` is `10.0.2.2:8080` on Android and `localhost:8080` on iOS;
    `csuporka.localHost` replaces the host for a phone. `staging` and `production` are `.invalid`
    placeholders until `infra-vps`.
  - Plain HTTP is allowed only to local hosts: on Android in debug builds
    (`androidApp/src/debug/res/xml/network_security_config.xml`), on iOS through
    `NSAllowsLocalNetworking`.
- **Decided in `app-recipes-ui`** (decisions of that OpenSpec change), the first feature and the
  pattern for the next ones:
  - A feature is one package (`.recipes`) with its repository interface, Koin module, routes,
    screens and ViewModels, all `internal`. Its screens join a tab's graph through a
    `NavGraphBuilder` function (`recipesScreens`), which `AppNavigation` calls.
  - A screen file holds the Root (ViewModel, events) and the Screen (state in, actions out). The
    ViewModel's file holds State, Action and Event. The state keeps the `DataError` and the screen
    picks the text; there is no `UiText`.
  - ViewModels come from `koinViewModel()`. A route's argument reaches the ViewModel as a Koin
    parameter (`parametersOf`), not through `SavedStateHandle`.
  - A screen that shows data loads it every time it is shown, and keeps the earlier content while it
    reloads.
  - A failure blames the connection only for `NoConnection` and `Timeout`, in the text and in the
    picture.
  - Every feature screen sits in `AppPage`: the plain background, the top bar when it has one, at most 600dp wide.
    No grid, margin line, shadow, tilt or logo; the logo is only on the sign-in.
  - Lists come in the backend's order; the app does not sort them.
- **Decided in `app-recipes-form`** (decisions of that OpenSpec change), the pattern for forms:
  - A form is a task: `AppNavigation` hides the bottom bar and the rail for its route. The X and back
    ask before typed content is lost.
  - The save button is active at first. A refused save shows the errors, moves to the first one and
    disables the button until all are fixed.
  - The typed content is a class of its own (`RecipeFormFields`), with `TextFieldState`s, held by the
    ViewModel. It gets its rules from the contract's validator, and removes spaces around the texts.
  - A value from a fixed list is chosen on an `AppSheet`, never typed.
- **Decided in `app-recipes-picker`** (decisions of that OpenSpec change):
  - `AppSheet` is a bottom sheet below 600dp and a card in the middle of the window from 600dp;
    `areSheetsCards()` tells which. A bottom sheet ends below the status bar.
  - `RecipePickerSheet` asks what to cook on a day and gives the chosen recipe to its caller, which
    closes it. It shares `recipeRows` and `RecipeListViewModel` with the collection.
  - State that must survive the change between the two forms is remembered outside the sheet.
- **Decided in `app-planner-week`** (decisions of that OpenSpec change):
  - Today comes from `Plan.today`, never from the device's clock. Only `InMemoryPlanRepository`,
    which stands in for the backend, reads the clock.
  - Pure functions in `PlannerWeek.kt` turn a `Plan` into days and variety marks; the rows only
    draw them.
  - Date texts come from `PlannerDates.kt` and the `date_*` resources, not from the platform.
  - The recipe screens are in the Tervező and the Profil graph, so a recipe opens in the tab it was
    tapped in (`RecipePanes`).
  - `AppLoadFailed` is the state of every screen whose first load failed.
- **Decided in `app-shopping-ui`** (decisions of that OpenSpec change):
  - Asking for the shopping list brings it up to date with the plan; there is no button for it.
  - A tap that should feel instant is shown before it is saved and taken back with a toast when
    saving fails (`ShoppingListViewModel`). A load never overwrites a mark that is being saved.
  - The plus beside the title opens a sheet that adds a manual item. The sheet has no Figma design.
- **Decided in `app-household-ui`** (decisions of that OpenSpec change):
  - QRose draws the invite's QR code. CameraX and ML Kit's bundled model read it on Android,
    AVFoundation on iOS. The code holds `csuporka://invite/<invite code>` (`InviteLink.kt`).
  - `QrScanner` and `rememberCameraAccess` are the only platform code; `ScannerScreen` around them
    is common and takes the camera's picture as a slot, so tests use a fake one.
  - The scanner fills the whole window. A screen that does so pads with
    `WindowInsets.safeDrawing.asPaddingValues()`, not with `safeDrawingPadding()`.
  - A screen gives its result back through the `savedStateHandle` of the entry that opened it
    (`leaveInvite`).
  - To try the scanner on an emulator, start it with `-camera-back virtualscene
    -virtualscene-poster table=<QR code>.png`, open the scanner and play the emulator's macro
    `Walk_to_image_room` (`adb emu automation play <full path>`).
- **Decided in `app-auth-ui`** (decisions of that OpenSpec change):
  - `SessionGate` in `.app` stands above `AppNavigation` and follows `AuthRepository.session`. A
    screen that ends the session only calls `signOut()`; it does not navigate. The signed-in part has
    its own ViewModels, which are cleared with the session.
  - Google comes through Credential Manager on Android and the GoogleSignIn Swift package on iOS
    (`GoogleSignInProvider.swift` behind `GoogleSignInBridge`), Apple through AuthenticationServices
    on iOS. Android does not offer Apple yet.
  - Client IDs come from `csuporka.googleClientId` and `csuporka.appleClientId` (see `README.md`).
    Without one, only a `local` build signs in, with a sample token (`ConfiguredProviderSignIn`).
  - The provider gets the hash of the nonce, the repository the raw nonce.
- **Decided in `app-notifications-ui`** (decisions of that OpenSpec change):
  - Firebase Cloud Messaging carries the push messages: `PushService` and `CsuporkaApplication` on
    Android, `AppDelegate.swift` on iOS. Both hand what they hear to `PushMessages`. Its settings
    files are never committed; without them the app builds and gets no messages (see `README.md`).
  - Firebase knows a device by its installation ID. Do not use its older registration token.
  - `ReminderPrompt` explains the reminder once per device, between the sign-in and `AppNavigation`.
  - `NotificationAccess` is the phone's permission. It comes from Koin as `NotificationAccessSource`;
    a test that shows `App()` adds `notificationAccess()` to its modules.
  - A tap on a message opens Tervező (`openPlanner`). A message that arrives while the app is open is
    not shown.
- **Decided in `app-planner-history`** (decisions of that OpenSpec change):
  - The clock icon beside the title loads seven more past days; the list never loads them by itself. A
    past day can be opened but not changed.
  - A reload also covers the past days shown, and the state changes once, when both answers are
    there.
  - `PlannerHeader` describes the seven days from the first one on the screen, and never starts after
    today. It stays above the days from a window height of 560dp divided by the text scale; below
    that it scrolls with them.
- **Decided in `app-planner-simple`** (decisions of that OpenSpec change), the first simplified screen:
  - `VarietyBlock` is hidden while no shown day has a recipe, and takes two rows when a name does
    not fit in a sixth of the width.
  - `ScrollToAddedDays` brings added past days on the screen; coming back to it does not scroll.
- **Decided in `app-recipe-form-simple`** (decisions of that OpenSpec change):
  - The form saves with a check icon and deletes with the red trash icon beside it; the details have
    no delete. Two `AppIconButton`s stand beside each other without a gap, because their slots have it.
  - What is needed less often is a `FoldedRow`: the description unfolds in place, the categories are
    chosen on `CategorySheet`, which stays open. A refused save unfolds a description with an error.
  - A screen that covers two panes and removes what is open in them calls `closePane` on the entry
    below it (`leaveDeletedRecipe`).
- **Decided in `app-recipes-simple`** (decisions of that OpenSpec change):
  - `RecipeRow` shows the name and every category; the collection and the picker pass their own inset.
  - The collection's search opens in the `middle` of `AppBackTopBar`. It gets the cursor only after
    the tap that opens it.
  - The details show links only in the text (`findLinks`). The shopping list shows the text and the
    links apart (`takeLinksApart`).
- **Decided in `app-shopping-simple`** (decisions of that OpenSpec change):
  - `ShoppingList.merge()` makes one row of the same ingredient of several recipes. Names are the same
    only when they differ in case or outer spaces. One tap checks all the items of a row.
  - `HungarianOrder` in `.domain` sorts names by the Hungarian alphabet. The list's ingredients are the
    one exception to showing lists in the backend's order.
  - "Kipipálva" and the recipes are `FoldRow`s. What is open is saved with the screen (`ShoppingFolds`).
  - `NameWithValue` puts a value beside a name, and below it when the name's longest word does not fit.
- **Decided in `app-profile-simple`** (decisions of that OpenSpec change), the last simplified screens:
  - Every screen stands `CsuporkaTheme.layout.pageEdge` (24) from both edges, and the shared components
    do so by themselves. `AppLoading`, `AppEmptyState` and `AppLoadFailed` take another `inset` on a sheet.
  - The profile shows no number of recipes. `ProfileContent.recipeCount` is for `JoinSheet`.
- **Decided in `app-recipes-tablet`** (decisions of that OpenSpec change):
  - Two screens stand side by side when the room beside the rail, divided by the text scale, is at
    least 680dp (`hasRoomForPanes`). `AppNavigation` measures it once and provides `LocalHasPanes`.
  - `DetailPanes` in `.panes` shows a screen with what was opened from it: in the second pane, or as
    a route in a narrow window. The route's destination calls `MoveToPaneWhenWide`, so what is open
    stays open when the window is resized. `RecipePanes` is the same for recipes.
  - What is open is kept in the first screen's `savedStateHandle`; its ViewModel lives until it
    closes. The first screen loads again when its key changes (`deletions`, `savedSettings`).
  - The planner has the shopping list beside it (`ShoppingListPane`), unless no day has a recipe. The
    list's own tab has two columns from a page width of 560dp.
  - A UI test of two panes needs `WithFittedWindow`, which lays the shell out at the full width on a
    screen of any size.
- **Current state:** root project `Csuporka-mobile` with two modules: `:shared` (Android namespace
  and code package `com.prekogdevs.csuporka.mobile`) and `:androidApp` (namespace and package
  `com.prekogdevs.csuporka.mobile.android`), plus the Xcode project `iosApp/`, which embeds
  `:shared` as the framework `Shared`. Versions come from `../gradle/libs.versions.toml`; there is
  no catalog inside `mobile/`. `:shared` depends on `com.prekogdevs.csuporka:contract` in
  `commonMain`, built from `../contract`. Modules refer to each other through typesafe accessors
  (`projects.shared`). The app shows the Figma Bottom Nav or Nav Rail. `.designsystem` holds the theme, the icons and the shared components. Koin
  provides the `Environment`, the `HttpClient`, the `ApiClient` and the repositories and
  ViewModels of the sign-in, the recipes, the planner, the shopping list, the profile and the notifications. The app opens on the sign-in (`.auth`), whose session is in memory, so every start asks again. Tervező shows the coming seven days (`.planner`) from a
  sample week in memory, and past days seven at a time; planning is not built yet. Bevásárlás
  (`.shopping`) builds its list from that week, merged by ingredient, with check marks and manual items in memory. `.domain`
  holds the `Result` and error types, the domain models, the recipe check and the category and unit
  labels. Profil (`.profile`) shows a sample
  user and creates, shares and joins a household in memory; its row "Receptek" opens the recipe collection (`.recipes`): search,
  details, links, adding, editing and deleting, on sample recipes in memory. Nothing opens
  `RecipePickerSheet` until `app-assign-ui`. No screen calls the backend yet.
- **Known conflicts with the skills:** `kmp-module-structure` prescribes `:composeApp`, `core:*`
  and `feature:*` modules; `kmp-data-layer` and `kmp-integration-testing` use Room and
  offline-first. The breakdown says one shared module and no local database. `kmp-navigation` and
  `kmp-di-koin` wire the graphs and Koin modules in `:composeApp`; here that is the `.app` package
  of `:shared`. Don't follow the skill here; if you think the skill's approach is better, propose
  it.

## 4. UI: Figma is the single source of truth

Figma file: https://www.figma.com/design/ZB9EzZ2wRAPHZXDgsdxIOK/Csuporka-designs?node-id=3-3
(file key `ZB9EzZ2wRAPHZXDgsdxIOK`, entry node `3:3`).

- Every screen and component is built from Figma. Read it with the Figma MCP; invoke the
  **figma:figma-design-to-code** skill before calling `get_design_context`.
- **Figma is read-only for you.** Never create, edit or delete anything in the Figma file.
- Use the Figma variables (`color/*`, `space/*`, `radius/*`) and text styles as the source of the
  theme tokens. Don't hardcode values that have a token, and don't invent colors, sizes, spacing,
  fonts, radii or icons. The design has no shadows.
- Screens exist for a large phone (393 × 852), a small phone (360 × 780) and a tablet
  (820 × 1180), each in light and dark. Match the size and mode you're working on.
- Use the copy from Figma exactly, as Hungarian string resources (§3).
- **If Figma doesn't cover something** (a state, a size, an interaction, an animation, a message),
  ask. Don't design it yourself.
- **If Figma disagrees with anything else** (chunk docs, `../docs/design/`, existing code, a skill),
  Figma wins, but tell me about the mismatch. `../docs/design/` is background material, not a spec.
- If something in Figma looks wrong, impossible in Compose, or inconsistent, say so and propose a
  fix. Don't silently "correct" it.

## 5. API and networking

- Networking uses **Ktor**. Request and response types come from `contract/`; don't redefine them
  in the app. App-only types (UI models, domain models) stay in the app.
- There is **no fake API layer**. The one exception to test doubles is `InMemoryRecipeRepository`,
  which shows 14 sample recipes until `app-recipes-connect` deletes it (`app-recipes-ui` D2). A feature's
  `app-*-ui` chunk builds its screens, ViewModels and repository interface on the app's domain models (from `app-scaffolding`), tested with test
  doubles. Its `app-*-connect` chunk adds the real data source on the contract types and is checked
  by hand against a local backend. `app-api-client` owns the Ktor pipeline.
- Base URLs, environments, timeouts, retries, token storage and refresh behavior, error mapping and
  user-facing error messages are decisions. Ask.
- A change to the contract is cross-build (backend and mobile). A breaking change (removing or
  renaming a field, making it required) is a decision: propose it and ask first.

## 6. Testing

Every kind of test is expected:

- **Unit tests:** pure logic in memory (ViewModels, mappers, validators), following **kmp-unit-testing**.
- **Integration tests:** real classes wired together with Ktor `MockEngine` at the network edge,
  following **kmp-integration-testing** (ignore its Room parts; see §3).
- **UI tests:** Compose UI tests in `commonTest`, following **kmp-ui-testing**. Name them
  `*UiTest`. After typing, press a button below the field with `pressBelowField()`: the opening
  keyboard moves the button, and `performClick()` can miss it.
- **Resource tests:** a test that reads Compose resources (`getString`) without rendering UI is
  named `*ResourceTest`. The Android host run cannot read the resources, so the host tests skip
  `*ResourceTest` as they skip `*UiTest`; both run on an emulator and on the iOS simulator.
- Assertions use AssertK.
- Tests never call a real backend.
- A chunk of work is done only when `./gradlew build` passes and the app launches on Android and iOS.

## 7. Commands

Run from `mobile/`:

- `./gradlew build` – compile both targets and run all tests
- `./gradlew :androidApp:assembleDebug` – build the Android app
- `./gradlew :shared:testAndroidHostTest` – Android host tests
- `./gradlew :shared:iosSimulatorArm64Test` – iOS simulator tests, including the UI and resource tests
- `./gradlew :shared:connectedAndroidDeviceTest` – tests on a running Android emulator or device,
  including the UI and resource tests (`*UiTest` and `*ResourceTest`, which the host tests skip)
- `./gradlew coverageReport` – run the Android host tests and write a coverage report to
  `shared/build/reports/kover/html/index.html`. It leaves out the UI, which the host tests skip. Use
  the full task name. Nothing enforces a minimum, and CI doesn't run it.
- `./gradlew coverageDiff` – the same tests, but list only the untested lines among those that differ
  from `origin/main`, committed or not. Run it before suggesting a commit that adds logic. Needs
  `uv` (`brew install uv`), which runs diff-cover.
- `./gradlew mutationReport` – PIT changes the logic in small ways, runs the Android host tests on each
  change and writes the ones no test notices to `shared/build/reports/pitest/index.html`. It takes
  about two minutes and leaves out the same UI code as the coverage. Use the full task name.
  `-Pmutation.threads=4` limits the threads (default: all processors) and `-Pmutation.minScore=60`
  fails below a score; nothing sets a minimum, and CI doesn't run it. Many survivors in `suspend` code
  and inlined lambdas come from the Kotlin compiler: read the line before writing a test for it. The
  plugin is in `../mutation-testing`.
- `-Pcsuporka.environment=staging` on any of these – build for another environment (`local`,
  `staging` or `production`; default `local`). Xcode builds read `CSUPORKA_ENVIRONMENT` from
  `iosApp/Configuration/Config.xcconfig`; `xcodebuild … CSUPORKA_ENVIRONMENT=staging` overrides it.
- `-Pcsuporka.localHost=my-mac.local` – host of the local backend for a build on a phone (see
  `README.md`); Xcode builds read `CSUPORKA_LOCAL_HOST` from the same file
- `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -destination 'generic/platform=iOS Simulator' -derivedDataPath iosApp/build CODE_SIGNING_ALLOWED=NO build`
  – build the iOS app for the simulator from the command line
- iOS app: open `iosApp/iosApp.xcodeproj` in Xcode and run it from there

CI: `.github/workflows/mobile.yml` runs on every push that changes `mobile/`, `contract/`, the
shared catalog or the workflow itself. Its `android` job builds the debug app, runs the host
tests, and runs the device tests on an API 35 emulator; its `ios` job runs the iOS simulator tests
and builds the iOS app with `xcodebuild`.

## 8. Configuration and secrets

- `local.properties` and any secret files are git-ignored. **Never print or commit secrets**
  (API keys, OAuth client IDs, signing material, `google-services.json`, `GoogleService-Info.plist`).
- New configuration values follow **kmp-di-koin**. Their names and defaults are decisions: ask.

## 9. Git workflow

- Solo project: work directly on `main`.
- **As soon as a logical chunk of work is done and `./gradlew build` passes, suggest a commit
  right away.** Give the message and the files it includes. **Don't run `git commit`.** I review
  it first, and you commit only if I explicitly approve that commit.
- **Never suggest a commit while anything is broken**: no compilation errors, no failing tests,
  no skipped failing tests.
- **Never push.** Pushing is mine.
- Message style follows the existing history: imperative mood, capitalized, no type prefix, no
  trailing period, a subject of at most ~72 characters, and the verb chosen by the kind of change
  (`Add`, `Fix`, `Update`, `Refactor`, `Remove`, `Rename`, `Test`, `Migrate`). Add a body only when
  the "why" isn't obvious. Examples from the history:
  - `Add Compose Multiplatform mobile project from template`
  - `Fix AGP version, add skills`

## 10. Skills map

Project skills live in `.claude/skills/`. Invoke the matching skill before you do the work.
Sections 1–9 override a skill wherever they disagree.

| Skill | Invoke when |
|---|---|
| `kmp-module-structure` | Setting up or changing the project layout, deciding where code lives, adding a dependency, touching Gradle settings, build-logic or the version catalog |
| `kmp-di-koin` | Setting up Koin, defining a module, providing a ViewModel or repository, starting Koin on Android / iOS |
| `kmp-data-layer` | Data sources, repositories, mappers, the Ktor `HttpClient`, token handling (no Room, no offline-first: §3) |
| `kmp-error-handling` | Result wrapper, error types, mapping and handling failures |
| `kmp-presentation-mvi` | ViewModels, screen state / actions / events, Root/Screen composables, UiText |
| `kmp-navigation` | Routes, nav graphs, bottom navigation, navigating between screens (graphs are wired in `.app`: §3) |
| `kmp-compose-architecture` | Screen structure, state ownership, side effects, lazy layouts, recomposition |
| `kmp-compose-components` | Any non-screen composable: design-system components, previews, theme usage, string resources |
| `kmp-unit-testing` | Unit tests for ViewModels, validators, mappers, use cases |
| `kmp-integration-testing` | Tests crossing the network edge with `MockEngine` |
| `kmp-ui-testing` | Compose UI tests and feature E2E tests |
| `figma:figma-design-to-code` | Before reading any Figma node to implement it (`get_design_context`) |
