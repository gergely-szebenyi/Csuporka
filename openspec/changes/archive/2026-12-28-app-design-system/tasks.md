# Tasks

## 1. Assets from Figma and the fonts

- [x] 1.1 Ask the user for the five static TTFs and place them in `mobile/shared/src/commonMain/composeResources/font/` under the names in design ("Fonts"): Baloo 2 SemiBold, Nunito SemiBold, Bold and ExtraBold, and Caveat Bold (D8, D29), and remove the Fredoka files the user placed there earlier. Settle the OFL license location with the user (design, "Open Questions"). Verify that exactly these five files are in the folder, and that `fontTools` shows for each the expected family, weight, no variation axes, and the letters ő, Ő, ű and Ű.
- [x] 1.2 Export every icon, category icon, Box Mark state, Decor symbol, illustration, `Logo/Pot`, `Wordmark` and `Wordmark Large` from Figma as SVG (design, "Icons and images"; Risks, the download route), leaving out "Icon/trashh" (D27). Convert them to vector drawable XML in `composeResources/drawable/`, named as in design. Export a dark version wherever the Figma dark frames show a different image. Verify all of the following:
  - the drawable count matches the Figma list in decisions.md Facts, minus "Icon/trashh";
  - `./gradlew :shared:generateComposeResClass` passes in `mobile/`.
- [x] 1.3 Read the dark-mode value of every color variable from a dark frame in Figma (design, Risks). Add a table of light and dark values for each color token to design.md, under "Tokens and the theme". Verify that every color in decisions.md Facts has both values in the table. If any has no dark value, stop and ask.

## 2. Theme

- [x] 2.1 Add `designsystem/theme`: the token classes, `Fonts.kt`, `MaterialMapping.kt`, `CsuporkaTheme` with its locals and accessor object, and `SizeVariant.kt` with `SizeVariantTest` (design, "Tokens and the theme", "Fonts", "Small-phone sizes"; D7, D8, D10, D17). Verify all of the following:
  - `SizeVariantTest` passes on the Android host and on the iOS simulator;
  - every token name traces to a Figma variable, style or effect name;
  - `grep -rn "Color(0x" mobile/shared/src/commonMain` finds hex values only in `Colors.kt`.
- [x] 2.2 Add `ReducedMotion.kt` with its `expect` declaration and the Android and iOS `actual`s, and provide `LocalReducedMotion` from `CsuporkaTheme` (design, "Reduced motion"; D19). Verify that `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes with warnings as errors.
- [x] 2.3 Add `ThemeUiTest`: dark colors under `darkTheme = true`, and a taller bottom bar with every label shown at `fontScale = 2f` (design, "Tests"; specs `mobile/app-theme`). The bar test is added in task 4.2, once the bar exists. Verify that the color test passes in `./gradlew :shared:iosSimulatorArm64Test` and in `./gradlew :shared:connectedAndroidDeviceTest`.

## 3. Icons and components

- [x] 3.1 Add `designsystem/icon/CsuporkaIcons.kt`, and add the three strings to `values/strings.xml`, with the Pull to Refresh text copied exactly from Figma (design, "Icons and images", "Strings"; D9, D18). Verify that `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes, and that every drawable from 1.2 is reachable through `CsuporkaIcons`.
- [x] 3.2 Add Paper Background, Margin Line, Page Title, Top Bar, Button, Icon Button, and their previews in light and dark, built from the Figma design context of each node (`figma-design-to-code` first). Add `AppButtonUiTest` and `AppIconButtonUiTest` (design, "Components", "Tests"; D18, D20, D21). Verify that both tests pass on the iOS simulator and on the Android emulator, and that every preview renders in Android Studio.
- [x] 3.3 Add Field, Search Field and Toggle with their previews, and `AppTextFieldUiTest` and `AppToggleUiTest` (design, "Components"). Verify that both tests pass on the iOS simulator and on the Android emulator.
- [x] 3.4 Add Dialog, Sheet, Sheet Header and Toast with their previews, and `AppDialogUiTest`, `AppSheetUiTest` and `AppToastUiTest` (design, "Components"; D22, D23, D24). Check first that the Material 3 sheet accepts the 250 ms slide (design, Risks); if it does not, stop and ask. Verify all of the following:
  - the three tests pass on the iOS simulator and on the Android emulator;
  - `AppSheetUiTest` covers the reduced-motion and the 250 ms cases.
- [x] 3.5 Add Note, Empty State, Loading and Pull to Refresh with their previews, and `AppLoadingUiTest` and `AppPullToRefreshUiTest` (design, "Components"; D25, D26). Verify that both tests pass on the iOS simulator and on the Android emulator.
- [x] 3.6 Add Section Header, List Row, End Note, Tag, Group Header, Box Mark, Shopping Item and Link Entry with their previews, and `AppShoppingItemUiTest` (design, "Components"; D28). Verify all of the following:
  - the test passes on the iOS simulator and on the Android emulator;
  - every component of D3 has a file in `designsystem/component/`, with previews in light and dark.

## 4. Navigation and the shell

- [x] 4.1 Add Nav Item, Nav Pot Item, Bottom Nav and Nav Rail with their previews (design, "Navigation"). Then rewrite `AppNavigation` on them, reading the width from `LocalWindowInfo`, and add `icon` to `TopLevelTab`. Remove `compose-material3-adaptiveNavigationSuite` from `mobile/shared/build.gradle.kts` and from `gradle/libs.versions.toml` (D13). Verify all of the following:
  - `grep -rn "adaptive" mobile/shared gradle/libs.versions.toml` finds nothing;
  - the existing `AppNavigationUiTest` passes unchanged on the iOS simulator and on the Android emulator;
  - `AppNavigationRestorationUiTest` passes on the Android emulator.
- [x] 4.2 Switch `App()` to `CsuporkaTheme` with `AppPaperBackground` and the insets, and give the three placeholders the paper background (design, "Edge to edge and system bars", "Navigation"; D15, D16). Extend `AppNavigationUiTest` with the icon and label check, and `ThemeUiTest` with the font-scale bar check (specs `mobile/app-navigation`, `mobile/app-theme`). Verify that both tests pass on the iOS simulator and on the Android emulator.
- [x] 4.3 Check the app by hand on the Android emulator and the iOS simulator, using the list in design ("Tests", "By hand"), and report what was seen. If the iOS status bar icons do not follow the theme, apply the fix in design ("Edge to edge and system bars"). Verify that every item on the list was checked on both platforms.

## 5. Documentation

- [x] 5.1 Update the docs:
  - `docs/breakdown/chunks/06-app-design-system.md`: a "Changes" section naming this change. "Done when" becomes previews of every component in light and dark (D6). Answer the open questions (D5, D8, D9, D11), and add the app icon and launch screen as a deferred question.
  - Chunks 10, 11, 12, 13 and 16 (`app-household-ui`, `app-notifications-ui`, `app-planner-ui`, `app-recipes-ui`, `app-assign-ui`): the components they now build (D4). The plan named them 11, 12, 13, 14 and 17, before `infra-vps` moved to the end of the breakdown on 2026-12-28 and the chunk files were renumbered.
  - `mobile/AGENTS.md` §3: add "Decided in `app-design-system`", update "Current state", and drop the `NavigationSuiteScaffold` line from the shell decisions' current wording.
  - `docs/breakdown/OVERVIEW.md`: the `mobile/` current state, and chunk 06's "Done when" in `graph.json` and `graph.html`.

  Verify that every decision the docs cite exists in this change's decisions.md, and that `grep -rn "showcase\|NavigationSuiteScaffold" docs mobile/AGENTS.md` finds only historical mentions.

## 6. Final checks

- [x] 6.1 Verify that `./gradlew build` passes in `mobile/`, that `./gradlew build` passes in `contract/` and in `backend/` (the catalog changed), and that `openspec validate app-design-system --strict` reports the change valid.
- [x] 6.2 Verify that `git status` lists no `local.properties`, no secret file and no build output among the files to commit.
- [x] 6.3 After the user approves the commits and the push, verify on GitHub (`gh run list`, `gh run view`) that the mobile workflow's `android` and `ios` jobs pass on that push, and that the contract and backend workflows pass. If a job is cancelled because no runner was available, re-run it. On 2026-12-28 the `android` job of run 52315992464 (`dfdc255`) passed; the user chose to archive before the `ios` job finished, which was then running the shared iOS tests. The contract and backend workflows passed on `52d63ad`.
