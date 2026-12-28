# Proposal

## Why

The app still uses the plain Material look: placeholder tabs without icons and the system font. Every feature UI chunk builds its screens from the Figma design system, so the theme, the fonts, the icons and the shared components have to exist first. This change brings the Figma "🍯 Design System" page into the app (D1).

## What Changes

- Add `CsuporkaTheme` in the new package `.designsystem.theme` (D7, D14):
  - It carries every Figma token: the colors, the text styles, spacing, radii, shadows, strokes and layout sizes. The colors are named after Material 3 roles, the other tokens after the Figma names in camelCase (D17).
  - It also fills the Material 3 `colorScheme` and `typography`, and the components wrap Material 3 components wherever one exists.
- The theme follows the system's light or dark setting and switches as soon as the setting changes. There is no in-app switch (D5).
- Bundle the Figma fonts as static TTFs: Baloo 2 SemiBold, Nunito SemiBold, Bold and ExtraBold, and Caveat Bold (D8). Baloo 2 replaced Fredoka in the Figma Display styles, because Fredoka has no ő or ű (D29).
- Text follows the system font size with no upper limit, and rows and controls grow with it (D11).
- Below 380dp window width the app uses Figma's small-phone sizes (D10).
- Draw the app edge to edge: the paper reaches behind the system bars, and the status bar icons match the theme (D16).
- Add a reduced-motion flag that turns the design system's animations into instant changes (D19).
- Export the icons, the Box Mark states, the Decor symbols, the five illustrations, the pot logo and the two wordmarks as vector drawables. They are reached through a `CsuporkaIcons` object (D9). The duplicate "Icon/trashh" is left out (D27).
- Add the shared components in `.designsystem.component` (D2, D3, D22):
  - Paper Background, Margin Line, Top Bar, Page Title;
  - Bottom Nav, Nav Rail, Nav Item, Nav Pot Item;
  - Button, Icon Button, Field, Search Field, Toggle;
  - Note, Toast, Empty State, Loading, Pull to Refresh;
  - Dialog, Sheet, Sheet Header;
  - Section Header, List Row, End Note, Tag, Group Header, Shopping Item, Link Entry.
- Settle how some components behave:
  - A disabled button of any variant takes the Figma Disabled look and cannot be clicked. The Button has no loading state (D20, D21).
  - The Top Bar's back and close buttons are labelled "Vissza" and "Bezárás". Every other icon-only button gets its label from the calling feature (D18).
  - A Dialog and a Sheet close on a tap outside and on Android back, and a Sheet also closes when dragged down (D24).
  - A wave runs along the Loading honey, which stays still under reduced motion (D25). Pull to Refresh uses the Material 3 gesture with a still Figma indicator (D26).
  - How long a Toast stays is left to `app-planner-ui` (D23).
- Replace the shell's `NavigationSuiteScaffold` with own Bottom Nav and Nav Rail composables (D13):
  - The tabs get their Figma icons.
  - Tervező becomes the raised Nav Pot Item.
  - The 600dp switch, the tab order and the tab behavior stay as they are.
  - The `material3-adaptive-navigation-suite` dependency is removed.
- The tab placeholders show the Paper Background with the tab's label in the middle (D15).
- Check the components with `@Preview`s in light and dark, with `*UiTest`s for their behavior and with unit tests for pure logic. There is no showcase screen and there are no screenshot tests (D6, D12).
- Move the single-feature components to their feature chunks' docs (D4). Update the `app-design-system` chunk's "Done when", answer its open questions, and add the app icon and launch screen as a deferred question.

Nothing is breaking: the app has not been released, and no other build depends on `mobile/`.

## Capabilities

### New Capabilities

- `mobile/app-theme`: how the whole app looks and adapts. It covers light and dark following the system, the Figma fonts and text scaling, the small-phone sizes, the system bars and reduced motion.
- `mobile/app-components`: how the shared building blocks behave wherever a feature uses them. It covers buttons, icon buttons, fields, the toggle, the dialog and the sheet, pull to refresh, the shopping item and the empty and loading states.

### Modified Capabilities

- `mobile/app-navigation`:
  - "The app has three top-level tabs": the tabs now show their Figma icons, and Tervező is the raised pot item.
  - "Tabs without a feature show a placeholder": the placeholder shows the paper background behind the label.

## Shared Specs

This change adds no `specs/contract/` requirement, changes none, and implements none. It does not touch the contract.

## Impact

- **Code**:
  - The new package `mobile/shared/src/commonMain/kotlin/.../designsystem/` with `.theme`, `.icon` and `.component`.
  - The reduced-motion flag gets an `expect` declaration with `actual`s in `androidMain` and `iosMain`.
  - `.app` (`App.kt`, `AppNavigation.kt`, `TopLevelTab.kt`) moves to `CsuporkaTheme` and the own bar and rail.
  - The three placeholder screens get the Paper Background.
- **Resources**:
  - `composeResources/font/` gets five TTFs, and `composeResources/drawable/` gets the exported vectors.
  - `values/strings.xml` gets "Vissza", "Bezárás" and "Frissítés…".
- **Platform shells**:
  - `MainActivity` already calls `enableEdgeToEdge()`. The status bar icon color follows the theme.
  - On iOS, `ContentView` already ignores the safe area. The shared code adds the insets.
- **Build**: `mobile/shared/build.gradle.kts` drops `compose.material3.adaptiveNavigationSuite`. The shared catalog `gradle/libs.versions.toml` loses that library entry, which also starts the contract and backend workflows.
- **Tests**:
  - `AppNavigationUiTest` checks the new bar and rail.
  - New `*UiTest`s for the components.
  - New unit tests for the small-phone size choice.
- **Docs**:
  - `docs/breakdown/chunks/06-app-design-system.md`;
  - the feature chunk files that receive components: planner-ui, recipes-ui, household-ui, notifications-ui and assign-ui;
  - `mobile/AGENTS.md` §3.
