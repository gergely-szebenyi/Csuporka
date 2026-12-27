# Design

## Context

After `app-scaffolding-domain`, `:shared` holds:

- the shell in `.app`: `App()` wraps `AppNavigation` in a plain `MaterialTheme`;
- the three placeholder screens in `.planner`, `.shopping` and `.profile`;
- the domain types in `.domain`.

`AppNavigation` switches between bar and rail with the material3-adaptive `NavigationSuiteScaffold`. It reads the window width through `currentWindowAdaptiveInfo()`, which comes from the same dependency. The navigation tests (`AppNavigationTestSupport.kt`) already set the width by providing their own `LocalWindowInfo`. They find a tab as the selectable node with the tab's label.

Relevant facts:

- **Edge to edge:** `MainActivity` already calls `enableEdgeToEdge()`, and `ContentView.swift` already lets the Compose view ignore the safe area.
- **Previews:** `compose.uiToolingPreview` is already in `commonMain`, so `@Preview` works in shared code.
- **Versions:** Compose Multiplatform 1.13.0 and Material 3 1.13.0.
- **Warnings:** `:shared` compiles with `allWarningsAsErrors`.
- **Figma:** Figma is read-only. The design system page is `0:1`, its tokens are on `66:440`, and the decisions' Facts list the section node ids.
- **Auto mode:** auto mode denies `curl`, so files from the web cannot be downloaded by the agent.

See `proposal.md` for the motivation and the three specs (`mobile/app-theme`, `mobile/app-components`, `mobile/app-navigation`) for the requirements.

## Goals / Non-Goals

**Goals:**
- A feature chunk can build its screens from `.designsystem` alone. No feature reads a hex value, a font file or a dp size of its own.
- Every token in Kotlin can be traced to its Figma variable or style by name (D17).
- The shell's navigation tests keep passing with the new bar and rail, with only the setup changed.

**Non-Goals:**
- The components of D4. Their feature chunks build them.
- Any feature screen, ViewModel or string beyond the design system's own three strings.
- Animations that Figma does not define. Only the 250 ms sheet and the 180 ms check are built. The new day's 1.5 s highlight belongs to `app-planner-ui`.
- The app icon and the launch screen (Deferred in decisions.md).

## Decisions

### Packages and files (D14)

```
com.prekogdevs.csuporka.mobile.designsystem
├── theme      CsuporkaTheme.kt (CsuporkaTheme, the CompositionLocals, the CsuporkaTheme accessor object),
│              Colors.kt, Typography.kt, Spacing.kt, Radius.kt, Shadows.kt, Strokes.kt, Layout.kt,
│              Fonts.kt, SizeVariant.kt, MaterialMapping.kt, ReducedMotion.kt (expect)
├── icon       CsuporkaIcons.kt
└── component  one file per component: Button.kt, IconButton.kt, TopBar.kt, PageTitle.kt, PaperBackground.kt,
               MarginLine.kt, BottomNav.kt, NavRail.kt, NavItem.kt, NavPotItem.kt, Field.kt, SearchField.kt,
               Toggle.kt, Note.kt, Toast.kt, EmptyState.kt, Loading.kt, PullToRefresh.kt, Dialog.kt,
               Sheet.kt, SheetHeader.kt, SectionHeader.kt, ListRow.kt, EndNote.kt, Tag.kt,
               GroupHeader.kt, ShoppingItem.kt, BoxMark.kt, LinkEntry.kt
```

The `actual`s of the reduced-motion flag live in `androidMain` and `iosMain`, in the same package.

### Tokens and the theme (D7, D17)

- Each token group is an `@Immutable` data class: `CsuporkaColors`, `CsuporkaTypography`, `CsuporkaSpacing`, `CsuporkaRadius`, `CsuporkaShadows`, `CsuporkaStrokes` and `CsuporkaLayout`. Their properties carry the Figma names in camelCase: `colors.honeyBg`, `colors.surface2`, `spacing.space16`, `radius.lgAlt`, `typography.displayHero`, `layout.screenEdge`.
- The colors exist twice: `LightColors` with the light values and `DarkColors` with the Figma variables' dark-mode values. The other groups exist once, except for the values D10 changes (see below).
- Each group has a `staticCompositionLocalOf`. Components read the tokens through an accessor object, as in `CsuporkaTheme.colors.ink` and `CsuporkaTheme.typography.bodyRegular`.
- `CsuporkaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content)` provides the locals and wraps `MaterialTheme`. The defaults make D5 work: `isSystemInDarkTheme()` changes when the system setting does. Previews and tests pass `darkTheme` explicitly.
- `MaterialMapping.kt` fills the Material `colorScheme` and `typography` from the tokens, so that Material components come out right without extra arguments. Examples: `background` is `bg`, `surface` is `surface`, `onSurface` and `onBackground` are `ink`, `primary` is `btn`, `error` is `rust`, `outline` is `line`. `bodyLarge` is `bodyRegular`, `labelLarge` is `displayButton`. Slots that Figma has no color for get the nearest token, never a new value.
- Shadows are not Material elevation. Each Figma effect becomes a small `Modifier` extension that draws it: `Shadow/Button` is a hard offset shape, `Shadow/Sticky` and `Shadow/Sheet` are blurred shadows with spread. The extensions are in `Shadows.kt`.

### Fonts (D8)

- The five static TTFs go to `composeResources/font/`: `baloo2_semibold.ttf`, `nunito_semibold.ttf`, `nunito_bold.ttf`, `nunito_extrabold.ttf` and `caveat_bold.ttf` (D29).
- `CsuporkaTypography` holds every Figma text style except Display/Wordmark and Display/Wordmark XL. Those two set only the logo text in Fredoka, and the app draws the wordmarks as vector images (D9), so no Fredoka file is bundled.
- `Fonts.kt` builds the three `FontFamily`s with `org.jetbrains.compose.resources.Font`. That function is `@Composable`, so the typography is built inside `CsuporkaTheme` with `remember`.
- The text styles set the line height from Figma and the letter spacing where Figma has one, for example −1 % on Hero, which becomes `(-0.01).em`. Their sizes are in `sp`, which makes D11 work: the system text size scales every style.

### Small-phone sizes (D10)

- `SizeVariant.kt` holds `enum class SizeVariant { Small, Default }` and a pure function `sizeVariantFor(windowWidth: Dp): SizeVariant`. It returns `Small` below 380dp. The unit test covers this function.
- `CsuporkaTheme` reads the window width from `LocalWindowInfo.current.containerDpSize.width`, the same source that `AppNavigation` uses for the 600dp switch. It provides the result as `LocalSizeVariant`.
- The tokens that differ by size, such as `displayHero` against `displayHeroCompact`, stay separate tokens as in Figma. The components choose between them by `LocalSizeVariant`. For example, `PageTitle` uses Hero or Hero Compact, and the bottom bar uses the Large or Small item sizes.

### Large text (D11)

Figma's heights become `heightIn(min = …)`, never a fixed `height`. Components put text in rows that can wrap and grow. The bottom bar and the rail size themselves to their content. A `*UiTest` sets `fontScale = 2f` and checks that the bar is taller and every label is shown.

### Edge to edge and system bars (D16)

- `App()` draws `PaperBackground` over the whole window. The content gets `WindowInsets.safeDrawing` as padding, apart from the edges where the bar or the rail already takes the insets. The bottom bar pads itself with the navigation-bar inset; the rail pads itself with the start and vertical insets.
- **Android:** `enableEdgeToEdge()` already uses `SystemBarStyle.auto`, which picks dark or light status bar icons from the system's dark-mode setting. Because the theme follows the same setting (D5), the icons always match. No change is needed in `MainActivity`.
- **iOS:** the default status bar style follows the system appearance in the same way. This is checked by hand on the simulator in both modes. If it does not follow, `MainViewController` sets the style from the theme.

### Reduced motion (D19)

- `ReducedMotion.kt` declares `@Composable expect fun rememberReducedMotion(): Boolean`. `CsuporkaTheme` provides the result as `LocalReducedMotion`.
- **Android:** the flag is `!ValueAnimator.areAnimatorsEnabled()`, which is false when the animator duration scale is 0. The minimum API 28 has it.
- **iOS:** the flag is `UIAccessibilityIsReduceMotionEnabled()`.
- Both are read again whenever the app comes to the foreground, through the lifecycle's `ON_RESUME`.
- The sheet and the check mark read `LocalReducedMotion`. Their animation spec becomes `snap()` when it is set. Tests provide the local directly.

### Icons and images (D9, D27)

- Every icon, Box Mark state, Decor symbol, illustration, the logo and the wordmarks are exported from Figma as SVG and converted to Android vector drawable XML in `composeResources/drawable/`. Compose Multiplatform reads the same XML on iOS.
- The file names are the Figma names in snake case with a group prefix: `icon_cart.xml`, `icon_category_fozelek.xml`, `decor_nav_underline.xml`, `box_mark_checked.xml`, `illustration_pot_fill.xml`, `logo_pot.xml`, `wordmark.xml`, `wordmark_large.xml`.
- `CsuporkaIcons` is an object with one property per image, named in camelCase after Figma: `CsuporkaIcons.cart`, `CsuporkaIcons.Category.fozelek`. Each property is a `DrawableResource`, used through `painterResource`.
- Icons drawn in `ink` take their color from the caller through `tint`. The multi-color images, such as the Google and Apple logos, the illustrations, the logo and the wordmarks, are drawn untinted. Where an image changes between light and dark, both versions are exported, and `CsuporkaIcons` picks one by theme.
- "Icon/trashh" is not exported (D27).

### Components (D3, D18, D20–D26, D28)

Every component takes a `modifier: Modifier = Modifier` as its first optional parameter. Copy comes from the caller, except for the three strings of the design system itself. Each component wraps the Material 3 component named below (D7):

| Component | Built on | Notes |
|---|---|---|
| Button | M3 `Button` with custom colors, shape and border; `Shadow/Button` drawn behind | `variant` (Primary, Secondary, Honey, Danger, Text, TextDanger, Google, Apple) and `size` (Default, Small). `enabled = false` uses the Disabled look for every variant (D21). No loading parameter (D20). |
| Icon Button | M3 `IconButton` | The minimum interactive size gives the 48-point touch area around the 44-point drawn button. `contentDescription: String` is required (D18). |
| Top Bar | Row of the design system's parts | The Brand, Back and Close types. The back and close labels come from `designsystem_back` ("Vissza") and `designsystem_close` ("Bezárás"). |
| Field, Search Field | M3 `OutlinedTextField`, with the label drawn above it | `isError` plus `errorMessage` show the Figma error state through `supportingText`. Material's error semantics announce the message with the field. Single and multiline. |
| Toggle | M3 `Switch` with Figma colors | The Disabled state is `enabled = false`. |
| Dialog | M3 `BasicAlertDialog` with Figma content | `onDismissRequest` is the cancel callback, so a tap outside and back count as cancel (D24). |
| Sheet | M3 `ModalBottomSheet` | `sheet` radius, Sheet Handle as the drag handle, `Shadow/Sheet`. Opens with a 250 ms slide (D22). Dismissal follows Material 3 (D24). Sheet Header is a separate composable. |
| Toast | M3 `SnackbarHost` with a custom `Snackbar` look | The caller passes the `SnackbarHostState` and chooses the duration (D23). |
| Pull to Refresh | M3 `PullToRefreshBox` with a custom indicator | The Figma indicator, refresh icon and `designsystem_refreshing` ("Frissítés…"), follows `state.distanceFraction` and stays while `isRefreshing`. No rotation (D26). |
| Shopping Item | Row with `Modifier.toggleable(role = Role.Checkbox)` | The whole row toggles (D28). Box Mark's check path draws with a 180 ms trim animation, or instantly under reduced motion. |
| Loading | Column with Pot Fill and a caption | Still (D25). The caption is a parameter. |
| Bottom Nav, Nav Rail, Nav Item, Nav Pot Item | Own layout | See "Navigation" below. |

The other components, Paper Background, Margin Line, Page Title, Note, Empty State, Section Header, List Row, End Note, Tag, Group Header and Link Entry, are plain layouts of text, icons and tokens. Where they can be tapped (List Row, Link Entry), they take an `onClick` and keep the 48-point minimum.

Each component file ends with `@Preview` functions for each state, in light and dark, through a private `CsuporkaPreview(darkTheme) { … }` helper (D6).

### Navigation (D13, D15)

- `AppNavigation` keeps its `NavHost`, `selectTab` and the tab order lists. `NavigationSuiteScaffold` is replaced:
  - below 600dp, a `Column` with the content above `BottomNav`;
  - from 600dp, a `Row` with `NavRail` left of the content.
- The width comes from `LocalWindowInfo.current.containerDpSize.width`, compared against 600dp, which replaces `currentWindowAdaptiveInfo()`. The test helper `WithWindowWidth` already provides this local and keeps working. Its KDoc is updated.
- `TopLevelTab` gains an `icon` (`CsuporkaIcons.cart` for Bevásárlás, `CsuporkaIcons.user` for Profil). Tervező has no icon of its own; its pot item draws the logo.
- Every item is `Modifier.selectable(selected, role = Role.Tab, onClick)` with merged semantics. The icon has `contentDescription = null`, so a screen reader reads only the label, and the tests' `hasText(label) and isSelectable()` lookup still finds exactly one node per tab.
- The active item has the bold label with `Decor/Nav Underline` below it. Nav Pot Item draws the raised circle and uses the Large, Small or Rail size.
- The placeholder screens wrap their label in `PaperBackground`, using a text style from the theme (D15). `App()` swaps `MaterialTheme` for `CsuporkaTheme`.
- The `compose-material3-adaptiveNavigationSuite` catalog entry and its `implementation` line are removed. Nothing else uses material3-adaptive or `androidx.window`.

### Strings

`values/strings.xml` gets a "Design system" group: `designsystem_back` ("Vissza"), `designsystem_close` ("Bezárás") and `designsystem_refreshing`. The last one holds the Pull to Refresh text exactly as Figma writes it.

### Tests (D12)

- **Unit (host, `commonTest`):** `SizeVariantTest`, for 379.9, 380 and 393dp.
- **`*UiTest` (device and simulator, `commonTest`):**
  - `ButtonUiTest`: a disabled button of each variant is not clickable and is announced as disabled. A re-enabled button reports taps.
  - `IconButtonUiTest`: the 48-point touch area. The Top Bar's back and close labels come from the resources.
  - `FieldUiTest`: typing; the error message is shown and is in the field's semantics.
  - `ToggleUiTest`: on and off; disabled.
  - `DialogUiTest`: the buttons call back; dismissing counts as cancel.
  - `SheetUiTest`: it closes and calls back. With `LocalReducedMotion` set, it is open after one frame. Without the flag, it is still moving at 125 ms and open at 250 ms, on the test clock.
  - `ToastUiTest`: the action calls back.
  - `PullToRefreshUiTest`: a swipe past the threshold calls `onRefresh`, and a short one does not.
  - `ShoppingItemUiTest`: tapping the name toggles the item; one checkbox node with the name and the state.
  - `LoadingUiTest`: the caption is shown.
  - `ThemeUiTest`: `darkTheme = true` gives the dark `bg`. A `fontScale` of 2 makes the bottom bar taller and shows every label.
- **`AppNavigationUiTest`:** existing tests unchanged, plus one check that each tab has its icon and announces only its label. `AppNavigationRestorationUiTest` is unchanged.
- **By hand, on the Android emulator and the iOS simulator:**
  - light and dark, and switching between them while the app is open;
  - the 360, 393 and 820 point sizes;
  - the largest text size;
  - reduced motion;
  - the status bar icons and the content clear of the system bars.

## Risks / Trade-offs

- [Figma's dark-mode token values were not read yet; `get_variable_defs` returned the light values.] → During apply, read the dark values from a dark frame of the Figma file. If a token has no dark value, ask; do not derive one.
- [The fonts and the exported SVGs cannot be downloaded by the agent, because auto mode denies `curl`.] → The five TTFs come from the user (Google Fonts, static instances of Baloo 2, Nunito and Caveat), placed into `composeResources/font/`. For the images, try the Figma MCP export first (`download_assets` or the asset sources of `get_design_context`). If that only gives URLs, ask the user to export them from Figma.
- [Material 3 1.13's `ModalBottomSheet` may not take an animation spec, so the 250 ms slide may not be possible with it.] → Check the API during apply. If it cannot be set, stop and ask, because D22 builds on it and the spec names 250 ms.
- [Three light-mode token pairs are below Figma's own 4.5:1 rule (`faint` on `surface-2` 4.23, `brand` on `bg` 4.23, `sage` on `sage-bg` 4.46; decisions.md Facts).] → The tokens are taken as they are, because Figma wins. The mismatch is reported to the user, who can change Figma. A pair used only for large text (at least 18pt, or 14pt bold) needs only 3:1.
- [`OutlinedTextField` places its own label and paddings; Figma draws the label above the field.] → The label is drawn outside the field, and `label = null` is passed. If Material's minimum height or paddings cannot match Figma, `BasicTextField` with a decoration box is used instead. This is still a Material 3 component, within D7.
- [Baloo 2's natural line height is 1.6 times its size (ascent 1078, descent 524 per 1000), much taller than Figma's Display line heights (1.0–1.25 times the size).] → Every text style sets Figma's `lineHeight` with `LineHeightStyle(Alignment.Center, Trim.None)`, and the previews are compared with the Figma frames. If the titles still sit too high or too low, stop and ask before changing a value.
- [Replacing `NavigationSuiteScaffold` drops its automatic inset handling.] → The bar and the rail take the insets themselves (see "Edge to edge"), and the manual check covers notched and home-indicator devices.
- [Many new resources make the first `generateComposeResClass` slower and the APK larger.] → Accepted. Only the used font weights are bundled (D8).

## Migration Plan

None: the app has not been released. Rolling back is reverting the change's commits. The shared catalog change also runs the contract and backend workflows, which must stay green.

## Open Questions

- Where the fonts' OFL license texts go in the repo (next to the fonts or in a `licenses/` folder). This is settled when the user provides the font files, and it changes neither the specs nor the tasks' order.
