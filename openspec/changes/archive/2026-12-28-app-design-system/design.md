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
│              (AppDialog.kt also declares one expect function; see "Components")
├── icon       CsuporkaIcons.kt
└── component  one file per component: AppButton.kt, AppIconButton.kt, AppTopBar.kt, AppPageTitle.kt, AppPaperBackground.kt,
               AppMarginLine.kt, AppBottomNav.kt, AppNavRail.kt, AppNavItem.kt, AppNavPotItem.kt, AppTextField.kt, AppSearchField.kt,
               AppToggle.kt, AppNote.kt, AppToast.kt, AppEmptyState.kt, AppLoading.kt, AppPullToRefresh.kt, AppDialog.kt,
               AppSheet.kt, AppSheetHeader.kt, AppSectionHeader.kt, AppListRow.kt, AppEndNote.kt, AppTag.kt,
               AppGroupHeader.kt, AppShoppingItem.kt, AppBoxMark.kt, AppLinkEntry.kt
```

The `actual`s of the reduced-motion flag live in `androidMain` and `iosMain`, in the same package.

### Tokens and the theme (D7, D17)

- Each token group is an `@Immutable` data class: `CsuporkaColors`, `CsuporkaTypography`, `CsuporkaSpacing`, `CsuporkaRadius`, `CsuporkaShadows`, `CsuporkaStrokes` and `CsuporkaLayout`. The colors are named after Material 3 roles: `colors.background`, `colors.honeyContainer`, `colors.onRust` (see "Color tokens, light and dark"). The other groups carry the Figma names in camelCase: `spacing.space16`, `radius.lgAlt`, `typography.displayHero`, `layout.screenEdge`.
- The colors exist twice: `LightColors` with the light values and `DarkColors` with the Figma variables' dark-mode values. The other groups exist once, except for the values D10 changes (see below).
- Each group has a `staticCompositionLocalOf`. Components read the tokens through an accessor object, as in `CsuporkaTheme.colors.onSurface` and `CsuporkaTheme.typography.bodyRegular`.
- `CsuporkaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content)` provides the locals and wraps `MaterialTheme`. The defaults make D5 work: `isSystemInDarkTheme()` changes when the system setting does. Previews and tests pass `darkTheme` explicitly.
- `MaterialMapping.kt` fills the Material `colorScheme` and `typography` from the tokens, so that Material components come out right without extra arguments. Examples: `background`, `surface`, `primary` and `outline` are the tokens of the same name, `onBackground` is `onSurface`, `error` is `rust`, `onError` is `onRust`. `bodyLarge` is `bodyRegular`, `labelLarge` is `displayButton`. Slots that Figma has no color for get the nearest token, never a new value.
- Shadows are not Material elevation. Each Figma effect becomes a small `Modifier` extension that draws it: `Shadow/Button` is a hard offset shape, `Shadow/Sticky` and `Shadow/Sheet` are blurred shadows with spread. The extensions are in `Shadows.kt`.

#### Color tokens, light and dark

The Figma "Color" collection has the modes Light and Dark, and every variable aliases a "Primitives" value in each mode. The Kotlin name follows Material 3 (D17): a token that plays a Material role takes that role's name (`color/bg/paper` is `background`, `color/border/line-2`, the stronger line, is `outline`); the others follow Material's custom color pattern (`color/bg/rust` is `rustContainer`, `color/text/on-danger` is `onRust`); a color that is the same in both modes ends in `Fixed`. `rust` and `honeyText` keep their hue names because Figma uses them as accents on several backgrounds, not only for errors or on their container (checked with `use_figma`, 2026-12-27). Values with an alpha are written as hex plus opacity. Source: `use_figma` reads of the collections, 2026-12-27.

| Figma variable | Kotlin | Light | Dark |
|---|---|---|---|
| color/bg/paper | `background` | #fbf6ee | #1e140e |
| color/bg/grid | `backgroundGrid` | #f0e3cf | #2a1d14 |
| color/bg/surface | `surface` | #ffffff | #2c1e15 |
| color/bg/surface-2 | `surfaceVariant` | #f5ebdd | #3a2a1e |
| color/bg/field | `textFieldContainer` | #ffffff | #251910 |
| color/bg/note | `noteContainer` | #fcefd6 | #4a3218 |
| color/bg/honey | `honeyContainer` | #fcefd6 | #4a3218 |
| color/bg/rust | `rustContainer` | #fbe6dc | #4a2318 |
| color/bg/sage | `sageContainer` | #e4ede0 | #24342a |
| color/bg/pot | `potContainer` | #3a2418 | #3e2b1d |
| color/bg/button | `primary` | #3a2418 | #e8a33d |
| color/bg/toast | `inverseSurface` | #3a2418 | #fbf6ee |
| color/bg/scrim | `scrim` | #3a2418 at 42 % | #000000 at 55 % |
| color/bg/qr-paper | `qrBackground` | #fffdf7 | #fff8ea |
| color/text/ink | `onSurface` | #3a2418 | #fbf6ee |
| color/text/muted | `onSurfaceVariant` | #7a5a45 | #dcc8b2 |
| color/text/faint | `onSurfaceFaint` | #866a56 | #a88e78 |
| color/text/honey | `honeyText` | #8a5212 | #f6c46a |
| color/text/brand | `brand` | #a8670f | #e8a33d |
| color/text/rust | `rust` | #b4451f | #f08a62 |
| color/text/sage | `sage` | #4f7356 | #a3c9a8 |
| color/text/on-button | `onPrimary` | #fbf6ee | #2a1a10 |
| color/text/on-toast | `inverseOnSurface` | #fbf6ee | #3a2418 |
| color/text/on-honey | `onHoney` | #3a2418 | #3a2418 |
| color/text/on-danger | `onRust` | #ffffff | #2a1a10 |
| color/text/toast-action | `inversePrimary` | #e8a33d | #8a5212 |
| color/text/on-pot | `onPotContainer` | #fbf6ee | #fbf6ee |
| color/border/line | `outlineVariant` | #e4d3bb | #3d2b1f |
| color/border/line-2 | `outline` | #dccab2 | #5a4332 |
| color/accent/honey | `honey` | #e8a33d | #e8a33d |
| color/accent/honey-light | `honeyLight` | #f6c46a | #f6c46a |
| color/accent/pot-lid | `potLid` | #c9822a | #c9822a |
| color/accent/margin | `marginLine` | #d9785a | #b05a40 |
| color/accent/highlight | `highlight` | #f6c46a at 75 % | #e8a33d at 55 % |
| color/accent/tape | `tape` | #e8a33d at 42 % | #e8a33d at 35 % |
| color/effect/shadow | `shadow` | #3a2418 at 45 % | #000000 at 60 % |
| color/effect/button-shadow | `buttonShadow` | #3a2418 at 18 % | #000000 at 40 % |
| color/effect/hairline | `hairline` | #3a2418 at 6 % | #3a2418 at 6 % |
| color/brand/google-bg | `googleButton` | #ffffff | #ffffff |
| color/brand/google-text | `onGoogleButton` | #1f1f1f | #1f1f1f |
| color/brand/apple-bg | `appleButton` | #000000 | #ffffff |
| color/brand/apple-text | `onAppleButton` | #ffffff | #000000 |
| color/fixed/on-photo | `onPhoto` | #fbf6ee | #fbf6ee |
| color/fixed/ink | `onSurfaceFixed` | #3a2418 | #3a2418 |
| color/fixed/muted | `onSurfaceVariantFixed` | #7a5a45 | #7a5a45 |
| color/fixed/honey-dark | `honeyTextFixed` | #8a5212 | #8a5212 |
| color/fixed/rust | `rustFixed` | #b4451f | #b4451f |

The collection has 47 color variables, more than the "about 26" in decisions.md Facts, which counted only those `get_variable_defs` returned for the tokens node.

### Fonts (D8)

- The five static TTFs go to `composeResources/font/`: `baloo2_semibold.ttf`, `nunito_semibold.ttf`, `nunito_bold.ttf`, `nunito_extrabold.ttf` and `caveat_bold.ttf` (D29).
- `CsuporkaTypography` holds every Figma text style except Display/Wordmark and Display/Wordmark XL. Those two set only the logo text in Fredoka, and the app draws the wordmarks as vector images (D9), so no Fredoka file is bundled.
- `Fonts.kt` builds the three `FontFamily`s with `org.jetbrains.compose.resources.Font`. That function is `@Composable`, so the typography is built inside `CsuporkaTheme` with `remember`.
- The text styles set the line height from Figma and the letter spacing where Figma has one, for example −1 % on Hero, which becomes `(-0.01).em`. Their sizes are in `sp`, which makes D11 work: the system text size scales every style.

### Small-phone sizes (D10)

- `SizeVariant.kt` holds `enum class SizeVariant { Small, Default }` and a pure function `sizeVariantFor(windowWidth: Dp): SizeVariant`. It returns `Small` below 380dp. The unit test covers this function.
- `CsuporkaTheme` reads the window width from `LocalWindowInfo.current.containerDpSize.width`, the same source that `AppNavigation` uses for the 600dp switch. It provides the result as `LocalSizeVariant`.
- The tokens that differ by size, such as `displayHero` against `displayHeroCompact`, stay separate tokens as in Figma. The components choose between them by `LocalSizeVariant`. For example, `AppPageTitle` uses Hero or Hero Compact, and the bottom bar uses the Large or Small item sizes.

### Large text (D11, D42)

Figma's heights become `heightIn(min = …)`, never a fixed `height`. Components put text in rows that can wrap and grow. The bottom bar and the rail size themselves to their content. The nav labels are the one exception: they stay on one line and shrink with `TextAutoSize.StepBased` (no smaller than 6sp, no larger than the style's size) when they would be wider than their item (D42). A `*UiTest` sets `fontScale = 2f` and checks that the bar is taller and every label is shown whole.

### Edge to edge and system bars (D16)

- `App()` draws `AppPaperBackground` over the whole window, and nothing else draws the paper behind a screen, so the grid runs on unbroken below the status bar (D41). `AppNavigation` pads the screens with `WindowInsets.safeDrawing`, apart from the edges where the bar or the rail already takes the insets: above the bar, the top and the sides; beside the rail, the top, the end and the bottom. The bottom bar pads itself with the navigation-bar inset; the rail pads itself with the start and vertical insets.
- **Android:** `enableEdgeToEdge()` already uses `SystemBarStyle.auto`, which picks dark or light status bar icons from the system's dark-mode setting. Because the theme follows the same setting (D5), the icons always match. No change is needed in `MainActivity`.
- **iOS:** the default status bar style follows the system appearance in the same way. This is checked by hand on the simulator in both modes. If it does not follow, `MainViewController` sets the style from the theme.

### Reduced motion (D19)

- `ReducedMotion.kt` declares `expect fun isReducedMotionEnabled(): Boolean`, and the common `@Composable fun rememberReducedMotion()` keeps its value in state. `CsuporkaTheme` provides the result as `LocalReducedMotion`. Only the platform read is `expect`, so the lifecycle handling below is written once.
- **Android:** the flag is `!ValueAnimator.areAnimatorsEnabled()`, which is false when the animator duration scale is 0. The minimum API 28 has it.
- **iOS:** the flag is `UIAccessibilityIsReduceMotionEnabled()`.
- Both are read again whenever the app comes to the foreground, through the lifecycle's `ON_RESUME`.
- The sheet and the check mark read `LocalReducedMotion`. Their animation spec becomes `snap()` when it is set. Tests provide the local directly.

### Icons and images (D9, D27)

- Every icon, Box Mark state, Decor symbol, illustration, the logo and the wordmarks are exported from Figma as SVG and converted to Android vector drawable XML in `composeResources/drawable/`. Compose Multiplatform reads the same XML on iOS.
- The file names are the Figma names in snake case with a group prefix: `icon_cart.xml`, `icon_category_fozelek.xml`, `decor_nav_underline.xml`, `box_mark_checked.xml`, `illustration_pot_fill.xml`, `logo_pot.xml`, `wordmark.xml`, `wordmark_large.xml`.
- `CsuporkaIcons` is an object with one property per image, named in camelCase after Figma: `CsuporkaIcons.cart`, `CsuporkaIcons.Category.fozelek`. Each property is a `DrawableResource`, used through `painterResource`.
- Icons drawn in `onSurface` take their color from the caller through `tint`. The multi-color images, such as the Google and Apple logos, the illustrations, the logo and the wordmarks, are drawn untinted. Where an image changes between light and dark, both versions are exported, and `CsuporkaIcons` picks one by theme, reading `CsuporkaTheme.isDark` (`LocalCsuporkaIsDark`, provided by `CsuporkaTheme`).
- The export ran through `use_figma` with `exportAsync({ format: 'SVG_STRING' })`, read only; each local SVG was checked against Figma by length and hash. Android Studio's own converter (`Svg2Vector` from `sdk-common.jar`) turned them into vector drawables.
- The single-color images (the icons, the category icons, the Box Mark states and the Decor symbols) are bound to one color variable and are tinted by the component with that token, so they have no dark file. The eight multi-color images (the five illustrations, `logo_pot`, `wordmark`, `wordmark_large`) have a `_dark` file: in it, each color whose Figma variable differs in Dark mode (ink, honey-bg, rust, faint, brand, surface) has that variable's Dark value. Honey and pot-lid are the same in both modes. `icon_google` keeps its fixed brand colors in both themes.
- The result is 57 drawables: the 49 Figma images without "Icon/trashh", and 8 dark variants.
- "Icon/trashh" is not exported (D27).

### Components (D3, D18, D20–D26, D28)

Every component takes a `modifier: Modifier = Modifier` as its first optional parameter. Copy comes from the caller, except for the three strings of the design system itself. Each composable is named `App` plus its Figma name (D30), so Field is `AppTextField`. Each component wraps the Material 3 component named below (D7):

| Component | Built on | Notes |
|---|---|---|
| Button | M3 `Button` with custom colors, shape and border; `Shadow/Button` drawn behind | `variant` (Primary, Secondary, Honey, Danger, Text, TextDanger, Google, Apple) and `size` (Default, Small). `enabled = false` uses the Disabled look for every variant (D21). No loading parameter (D20). |
| Icon Button | M3 `IconButton` | The minimum interactive size gives the 48-point touch area around the 44-point drawn button. `contentDescription: String` is required (D18). |
| Top Bar | Row of the design system's parts | The Brand, Back and Close types. The back and close labels come from `designsystem_back` ("Vissza") and `designsystem_close` ("Bezárás"). |
| Field, Search Field | Foundation's state-based `BasicTextField` with M3 `OutlinedTextFieldDefaults.decorator` and a Figma container | They take a `TextFieldState` that the feature holds; the value-based `BasicTextField` is deprecated and fails the build with warnings as errors (chosen by the user during apply). The label is drawn above the input and the error row (warn icon and `errorMessage`) below it, where Figma places them, because `supportingText` always indents 16dp. The input carries the label as its content description and the message as its error semantics, so screen readers announce both with the field. Single and multiline. |
| Toggle | Own drawing with `Modifier.toggleable(role = Role.Switch)` | The Material 3 `Switch` is fixed at 52×32 with a knob of 16, 24 or 28dp, so it cannot match Figma's 52×30 track and 21dp knob (D7, changed). The Disabled state is `enabled = false`, drawn at 40 % opacity. The knob moves without animation. |
| Dialog | M3 `BasicAlertDialog` with Figma content | `onDismissRequest` is the cancel callback, so a tap outside and back count as cancel (D24). The dialog fills the window and draws the Figma scrim itself; `dialogPropertiesWithoutScrim()` is an `expect` function that turns off the platform's dim, with an `actual` in `androidMain` and `iosMain` (D33). The confirm button is Danger Small and the cancel button Text, as in Figma. |
| Sheet | M3 `ModalBottomSheet` | `sheet` radius, Sheet Handle in Material's drag handle slot (which keeps its dismiss action for screen readers, labelled `designsystem_close`), `Shadow/Sheet` drawn so that it follows the sheet's offset. The handle slot also draws the paper and its grid for the whole sheet, so they scale with the sheet during the predictive back gesture. Material 3 takes the opening animation from `MaterialTheme.motionScheme`, so `AppSheet` wraps the sheet in a motion scheme whose default spatial spec is the 250 ms decelerate slide, or `snap()` under reduced motion (D22, D31); the content keeps the app's scheme. No half-open state: the sheet opens fully. Dismissal follows Material 3 (D24). Sheet Header is a separate composable with the optional date and the title; the handle that Figma puts in it is drawn by `AppSheet`. |
| Toast | M3 `SnackbarHost` with a custom look | `AppToastHost` places the toasts 16 from the screen sides and 100 above the bottom, as the Figma description says. The caller passes the `SnackbarHostState` and chooses the duration (D23). The action is at least 48 high (D32). |
| Pull to Refresh | M3 `PullToRefreshBox` with a custom indicator | The Figma indicator, refresh icon and `designsystem_refreshing` ("Frissítés…"), follows `state.distanceFraction` and stays while `isRefreshing`. No rotation (D26). |
| Shopping Item | Row with `Modifier.toggleable(role = Role.Checkbox)` | The whole row toggles (D28) and is at least 48 high; without `onCheckedChange` (a recipe's ingredient list) it has no box, cannot be tapped and keeps Figma's 40 (D38). A checked item is faint, with the rust strike (2 thick, 3 past the name, tilted 1.5°) drawn over each line of the name from its text layout. |
| Box Mark | Own drawing from the path data of the `box_mark_*.xml` files | The strokes keep their Figma widths (1.7, 2.2) at any size. When it turns Checked while shown, the check path draws with a 180 ms trim animation (`PathMeasure.getSegment`, read in the draw phase); it appears finished when first shown checked, and at once under reduced motion. Unchecking removes the check at once (D37). |
| List Row | Row with `Modifier.clickable` or `Modifier.toggleable(role = Role.Switch)` | Two overloads: one with `onClick`, an optional value and the chevron; one with `checked` and `onCheckedChange`, where the whole row is the switch and draws the toggle with `ToggleTrack`, the toggle's look without its own touch handling (D34). At least 54 high, as in Figma. |
| Loading | Column with Pot Fill drawn in code, and a caption | The pot is drawn on a `Canvas` from the path data of `illustration_pot_fill.xml`, in the tokens `surface` (inside), `honey`, `onSurface` (outline) and `potLid`, so the honey can move: a cosine wave (level 79, 5 high, 82 long, in the 120-unit viewport), clipped to the pot, is shifted right by one wave length every 1.5 s with `LinearEasing`, through `rememberInfiniteTransition`, read only in the draw phase. Under `LocalReducedMotion` the honey is the Figma path, still (D25, D19). `LoadingPot` is the pot alone, for the test. The caption is a parameter. |
| Bottom Nav, Nav Rail, Nav Item, Nav Pot Item | Own layout | See "Navigation" below. |

The other components, Paper Background, Margin Line, Page Title, Note, Empty State, Section Header, End Note, Tag, Group Header and Link Entry, are plain layouts of text, icons and tokens. Link Entry takes an `onClick` for the whole entry and is at least 48 high (D36); its link's wavy underline is drawn below the text, because Compose has no wavy decoration. Shopping Item, Group Header and List Row take the full width and leave 16 points free at their end, outside their line (D35).

Each component file ends with `@Preview` functions for each state, in light and dark, through a private `CsuporkaPreview(darkTheme) { … }` helper (D6).

### Navigation (D13, D15, D39, D40, D41, D42)

- `AppNavigation` keeps its `NavHost`, `selectTab` and the tab order lists. `NavigationSuiteScaffold` is replaced:
  - below 600dp, a `Column` with the content above `AppBottomNav`;
  - from 600dp, a `Row` with `AppNavRail` left of the content.
- The width comes from `LocalWindowInfo.current.containerDpSize.width`, compared against 600dp, which replaces `currentWindowAdaptiveInfo()`. The test helper `WithWindowWidth` already provides this local and keeps working. Its KDoc is updated.
- `TopLevelTab` gains an `icon` (`CsuporkaIcons.cart` for Bevásárlás, `CsuporkaIcons.user` for Profil). Tervező has no icon of its own; its pot item draws the logo.
- Every item is `Modifier.selectable(selected, role = Role.Tab, onClick)` with merged semantics. The icon has `contentDescription = null`, so a screen reader reads only the label, and the tests' `hasText(label) and isSelectable()` lookup still finds exactly one node per tab.
- The active item has the bold label with `Decor/Nav Underline` below it. Every item keeps the underline's room, so the bar stays 88 (Small: 76) high whichever tab is active (D40). Nav Pot Item draws the raised circle and uses the Large, Small or Rail size: the items take a `NavPlacement` (Bar or Rail), and in the bar the pot picks Large or Small from `CsuporkaTheme.sizeVariant`.
- The pot circle rises above the item's column, outside its bounds, so every tab's node has the same top. The raised part takes taps for the tab too, through a click with cleared semantics that shares the item's interaction source.
- `AppBottomNav` and `AppNavRail` take their items as a slot (`RowScope`, `ColumnScope`). Their system-bar padding is the larger of Figma's value and the inset: the bar's bottom is at least 18 (Small: 10), the rail's top at least 56 (D39).
- The `NavHost` is a `movableContentOf`, so the screens keep their composition when the window crosses 600dp.
- `AppNavigation` needs `CsuporkaTheme` around it. Task 4.1 switches `App()` from `MaterialTheme` to `CsuporkaTheme` so the app keeps running; task 4.2 adds the paper background and the insets.
- The placeholder screens draw only their label, in `displayTitle` and the ink color, on the paper that `App()` draws (D15, D41). `App()` swaps `MaterialTheme` for `CsuporkaTheme`.
- The `compose-material3-adaptiveNavigationSuite` catalog entry and its `implementation` line are removed. Nothing else uses material3-adaptive or `androidx.window`.

### Strings

`values/strings.xml` gets a "Design system" group: `designsystem_back` ("Vissza"), `designsystem_close` ("Bezárás") and `designsystem_refreshing`. The last one holds the Pull to Refresh text exactly as Figma writes it.

### Tests (D12)

- **Unit (host, `commonTest`):** `SizeVariantTest`, for 379.9, 380 and 393dp.
- **`*UiTest` (device and simulator, `commonTest`):**
  - `AppButtonUiTest`: a disabled button of each variant is not clickable and is announced as disabled. A re-enabled button reports taps.
  - `AppIconButtonUiTest`: the 48-point touch area. The Top Bar's back and close labels come from the resources.
  - `AppTextFieldUiTest`: typing; the error message is shown and is in the field's semantics.
  - `AppToggleUiTest`: on and off; disabled.
  - `AppDialogUiTest`: the buttons call back; a tap on the scrim counts as cancel, and a tap on the dialog does not.
  - `AppSheetUiTest`: it closes and calls back. With `LocalReducedMotion` set, it is open as soon as its window is laid out (three frames). Without the flag, it is still moving at 125 ms and open at 250 ms, on the test clock, with 50 ms for the frames before the slide starts.
  - `AppToastUiTest`: the action calls back and the toast goes away.
  - `AppPullToRefreshUiTest`: a swipe past the threshold calls `onRefresh`, and a short one does not.
  - `AppShoppingItemUiTest`: tapping the name checks and unchecks the item; one checkbox node with the name and the state.
  - `AppListRowUiTest`: a row with a toggle is one switch with its title, and tapping the title turns it on (D34).
  - `AppLoadingUiTest`: the caption is shown. On the test clock, a point just above the drawn honey's top is the pot's inside color at the start and honey 750 ms (half a wave) later; with `LocalReducedMotion` it is still the inside color 750 ms later.
  - `ThemeUiTest`: `darkTheme = true` gives the dark `bg`. A `fontScale` of 2 makes the bottom bar taller and shows every label whole, with no visual overflow.
  - `AppNavPotItemUiTest`: a tap on the part of the pot that rises above the bar selects the tab.
- **`AppNavigationUiTest`:** existing tests unchanged, plus one check that each tab has its icon and announces only its label. `AppNavigationRestorationUiTest` is unchanged. Their shared `ShellContent` wraps the shell in the light `CsuporkaTheme` and the paper, as `App()` does.
- **By hand, on the Android emulator and the iOS simulator:**
  - light and dark, and switching between them while the app is open;
  - the 360, 393 and 820 point sizes;
  - the largest text size;
  - reduced motion;
  - the status bar icons and the content clear of the system bars.

## Risks / Trade-offs

- [Figma's dark-mode token values were not read yet; `get_variable_defs` returned the light values.] → During apply, read the dark values from a dark frame of the Figma file. If a token has no dark value, ask; do not derive one. Resolved: the "Color" collection has a Dark mode for every variable (see the table in "Tokens and the theme").
- [The fonts and the exported SVGs cannot be downloaded by the agent, because auto mode denies `curl`.] → The five TTFs come from the user (Google Fonts, static instances of Baloo 2, Nunito and Caveat), placed into `composeResources/font/`. For the images, try the Figma MCP export first (`download_assets` or the asset sources of `get_design_context`). If that only gives URLs, ask the user to export them from Figma. Resolved: the user placed the TTFs, and the SVGs came as text through `use_figma` (see "Icons and images").
- [Material 3 1.13's `ModalBottomSheet` may not take an animation spec, so the 250 ms slide may not be possible with it.] → Check the API during apply. If it cannot be set, stop and ask, because D22 builds on it and the spec names 250 ms. Resolved: the sheet reads its animation from `MaterialTheme.motionScheme`, a stable public API (see "Components").
- [Three light-mode token pairs are below Figma's own 4.5:1 rule (`faint` on `surface-2` 4.23, `brand` on `bg` 4.23, `sage` on `sage-bg` 4.46; decisions.md Facts).] → The tokens are taken as they are, because Figma wins. The mismatch is reported to the user, who can change Figma. A pair used only for large text (at least 18pt, or 14pt bold) needs only 3:1.
- [`OutlinedTextField` places its own label and paddings; Figma draws the label above the field.] → The label is drawn outside the field, and `label = null` is passed. If Material's minimum height or paddings cannot match Figma, `BasicTextField` with a decoration box is used instead. This is still a Material 3 component, within D7. Resolved: Material's paddings and border widths are fixed, so the fields use the state-based `BasicTextField` with Material's decorator (see "Components").
- [Baloo 2's natural line height is 1.6 times its size (ascent 1078, descent 524 per 1000), much taller than Figma's Display line heights (1.0–1.25 times the size).] → Every text style sets Figma's `lineHeight` with `LineHeightStyle(Alignment.Center, Trim.None)`, and the previews are compared with the Figma frames. If the titles still sit too high or too low, stop and ask before changing a value.
- [Replacing `NavigationSuiteScaffold` drops its automatic inset handling.] → The bar and the rail take the insets themselves (see "Edge to edge"), and the manual check covers notched and home-indicator devices.
- [Many new resources make the first `generateComposeResClass` slower and the APK larger.] → Accepted. Only the used font weights are bundled (D8).

## Migration Plan

None: the app has not been released. Rolling back is reverting the change's commits. The shared catalog change also runs the contract and backend workflows, which must stay green.

## Open Questions

None. The fonts' OFL license texts go to `mobile/licenses/` as `OFL-Baloo2.txt`, `OFL-Nunito.txt` and `OFL-Caveat.txt`, in the repo but not in the app (decided by the user on 2026-12-27). Each font file also carries its copyright and license in its own metadata.
