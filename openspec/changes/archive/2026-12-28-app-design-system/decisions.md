# Decisions: app-design-system

Chunk: app-design-system
Confirmed by the user on 2026-12-27.

## Summary

Bring the Figma "🍯 Design System" page into the app as one change: the Figma tokens as a `CsuporkaTheme` on top of Material 3, light and dark following the system, the bundled Figma fonts, all icons, illustrations and the logo, and every component that the app frame or at least two features use. Single-feature components move to their feature UI chunks. The shell's placeholder navigation is replaced by the Figma Bottom Nav and Nav Rail with the pot item for Tervező. Components are checked with previews in light and dark, UI tests for their behavior and unit tests for pure logic; there is no showcase screen.

## Decisions

### D1: Number of changes

- **Question**: Into how many OpenSpec changes is the chunk split?
- **Decision**: One change, `app-design-system`, as in the bootcamp's web design system.
- **Alternatives**: Three (foundations, components, navigation); two (foundations and navigation, then components); four (foundations, shared components, feature components, navigation).
- **Why**: not given
- **Depends on**: none

### D2: What belongs in the design system

- **Question**: Which Figma components does this change build, and where do the others go?
- **Decision**: A component belongs here when the app frame or at least two different features use it. A component that only one feature uses is built in that feature's UI chunk. A component used by one feature and by a later chunk that builds on it goes into the earlier feature chunk.
- **Alternatives**: Every Figma component here, as the bootcamp did; only the components the chunk's scope names (day card, check/cross chip, day-count picker) here, the rest in the features.
- **Why**: not given
- **Depends on**: none

### D3: Components this change builds

- **Question**: Which components follow from D2?
- **Decision**: Paper Background, Margin Line, Top Bar (Brand, Back, Close), Page Title (all sizes), Bottom Nav, Nav Rail, Nav Item, Nav Pot Item, Button (every variant, including Google and Apple), Icon Button, Field (single and multiline, every state), Search Field, Toggle, Note, Toast, Empty State, Loading, Pull to Refresh, Dialog, Sheet Header, Section Header, List Row, End Note, Tag, Group Header, Shopping Item, Link Entry. Also every icon under "Icons" (including the category icons), the Box Mark states, the Decor symbols, the five illustrations, Logo/Pot, Wordmark and Wordmark Large. Toast, Loading and Toggle are built as general elements, although the Figma screens use them on one page or none. Pull to Refresh is shared because every screen reloads on a deliberate refresh (`docs/breakdown/OVERVIEW.md`), although Figma draws it only on the planner page.
- **Alternatives**: Build Toast, Loading and Toggle only once a second page shows them; keep Pull to Refresh in `app-planner-ui`.
- **Why**: User decision; Pull to Refresh because every screen refreshes on request.
- **Depends on**: D2
- **Changed** 2026-12-27: the bottom sheet container is added as a shared Sheet (D22).

### D4: Components that move to feature chunks

- **Question**: Which Figma components does this change leave to the feature chunks?
- **Decision**: `app-planner-ui`: Day Row, Today Row, Week Break, Earlier Hint, Variety Chip and Variety Block (`app-assign-ui` reuses them). `app-recipes-ui`: Recipe Row (`app-assign-ui` reuses it), Category Option, Ingredient Row, Ingredient Header, Input Cell, Link Card. `app-household-ui`: Avatar, Member, Profile Card, Dashed Box, QR Note. `app-notifications-ui`: Time Wheel. `app-assign-ui`: Stepper, the day-count picker. The chunk files are updated to match.
- **Alternatives**: as in D2
- **Why**: Follows from D2.
- **Depends on**: D2

### D5: Light and dark theme

- **Question**: How does the app choose between the light and the dark theme?
- **Decision**: It follows the system setting on Android and iOS and switches as soon as the setting changes. There is no in-app switch.
- **Alternatives**: System setting plus a switch on the Profil screen; light only in v1, with the dark colors as unused tokens.
- **Why**: Figma draws every screen in both modes and has no theme switch on the Profil screen.
- **Depends on**: none

### D6: How components are shown

- **Question**: How can the components be looked at?
- **Decision**: Only through `@Preview` functions, each in light and dark. There is no showcase screen in any build. The chunk's "Done when" changes from a showcase screen to previews of every component in light and dark.
- **Alternatives**: A showcase screen in `local` builds only; a hidden showcase screen in every build.
- **Why**: not given
- **Depends on**: none

### D7: Theme structure

- **Question**: How is the theme built in Compose?
- **Decision**: An own `CsuporkaTheme` that provides the Figma tokens (colors, text styles, spacing, radii, shadows, strokes, layout sizes) through CompositionLocals. It also fills the Material 3 `colorScheme` and `typography` from the tokens, and components wrap a Material 3 component wherever one exists.
- **Alternatives**: Own tokens without Material 3, components on foundation only; only a Material 3 theme with the tokens squeezed into its slots.
- **Why**: Material 3 brings focus handling and accessibility for free; the Figma palette and text styles do not fit the Material slots alone.
- **Depends on**: none
- **Changed** 2026-12-27: the Toggle is drawn by hand with `Modifier.toggleable(role = Role.Switch)`, because the Material 3 `Switch` has a fixed 52×32 track and a knob that changes size, which cannot match Figma; chosen by the user during apply.

### D8: Fonts

- **Question**: How do the Figma fonts reach the app?
- **Decision**: As static TTF files in `composeResources/font`, only the cuts Figma uses: Baloo 2 SemiBold, Nunito SemiBold, Nunito Bold, Nunito ExtraBold, Caveat Bold. They are loaded as Compose font resources on both platforms.
- **Alternatives**: Variable fonts (three files, weaker support on iOS); the system font.
- **Why**: Works the same on Android and iOS.
- **Depends on**: none
- **Changed** 2026-12-27: Fredoka SemiBold is replaced by Baloo 2 SemiBold (D29).

### D9: Icons, illustrations and logo

- **Question**: In which format do the icons, illustrations and logo reach the app?
- **Decision**: As vector drawables exported from the Figma SVGs into `composeResources/drawable`, used through `painterResource`. A `CsuporkaIcons` object gives them to the components.
- **Alternatives**: Kotlin `ImageVector` code; icons as `ImageVector` with illustrations and logo as drawables.
- **Why**: Works on both platforms and is easy to export again.
- **Depends on**: none

### D10: Small-phone sizes

- **Question**: From which width does the app use Figma's small-phone sizes?
- **Decision**: Below 380dp window width, the app uses the small-phone values (Display/Hero Compact, Display/Title Compact, the compact chips, the 76pt bottom bar, the small nav sizes). From 380dp it uses the default values.
- **Alternatives**: Below 393dp; at 360dp and below only.
- **Why**: The middle between Figma's two phone widths (360 and 393).
- **Depends on**: none

### D11: Large text

- **Question**: What happens when the user raises the system text size?
- **Decision**: Text follows the system font scale without an upper limit. The heights in Figma are minimum heights, so rows and controls grow with the text.
- **Alternatives**: Follow up to 1.5×; follow up to 2×.
- **Why**: Figma says rows grow with large text and gives no limit.
- **Depends on**: none

### D12: Tests

- **Question**: Which tests does the design system get?
- **Decision**: `*UiTest` Compose UI tests for the behavior of interactive components (for example: a disabled button cannot be clicked, a field in error shows its message, the toggle changes state, the dialog's buttons call back, the navigation marks the selected tab and shows its icon), run on an Android emulator and the iOS simulator. Unit tests for pure logic, such as choosing the small-phone sizes. No screenshot tests.
- **Alternatives**: Previews only, as the bootcamp did; UI tests plus screenshot tests (Roborazzi or Paparazzi, which run on the JVM).
- **Why**: `mobile/AGENTS.md` §6 expects every kind of test.
- **Depends on**: D6
- **Changed** 2026-12-27: the example no longer names a loading button, because the Button has no loading state (D20).

### D13: Navigation bar and rail

- **Question**: How are the Figma Bottom Nav and Nav Rail built?
- **Decision**: As own composables following Figma, with Tervező as the highlighted Nav Pot Item, and own code for the switch at 600dp. The `material3-adaptive-navigation-suite` dependency is removed. The `mobile/app-navigation` behavior (tab order, the 600dp switch, each tab keeping its place, back behavior) stays; only the requirement that tabs show no icon changes.
- **Alternatives**: `NavigationSuiteScaffoldLayout` from material3-adaptive with own bar and rail content.
- **Why**: Full control over the raised pot item.
- **Depends on**: none

### D14: Package

- **Question**: Where does the design system code live in `:shared`?
- **Decision**: In `com.prekogdevs.csuporka.mobile.designsystem`, with the sub-packages `.theme` (tokens, `CsuporkaTheme`), `.icon` and `.component`.
- **Alternatives**: `.ui`; `.core.ui`.
- **Why**: A clear name next to the feature packages.
- **Depends on**: none

### D15: Placeholder screens

- **Question**: What do the tab placeholders show until the feature chunks replace them?
- **Decision**: The Paper Background with the tab's label in the middle, in a theme text style. Nothing else. The `mobile/app-navigation` placeholder requirement changes only by the paper background.
- **Alternatives**: Unchanged apart from the theme's colors and fonts; Paper Background with Top Bar and Page Title.
- **Why**: not given
- **Depends on**: D13

### D16: System bars

- **Question**: How do the status bar and the navigation bar look?
- **Decision**: Edge to edge: the paper background reaches behind the system bars, the status bar icons are dark in the light theme and light in the dark theme, and content starts below the system bars (insets), on Android and iOS.
- **Alternatives**: Separate system bars in the `bg` color.
- **Why**: Figma draws the status bar over the paper on every screen.
- **Depends on**: D5

### D17: Token names in Kotlin

- **Question**: How are the tokens named in code?
- **Decision**: Colors are named after Material 3 roles: a token that plays a Material role takes that role's name (`colors.background`, `colors.primary`, `colors.onSurface`, `colors.outline`), the others follow Material's custom color pattern (`colors.rust`, `colors.onRust`, `colors.rustContainer`), and a color that is the same in both modes ends in `Fixed`. The KDoc of each color names its Figma variable. The other tokens keep the Figma variable and style names in camelCase: `spacing.space16`, `radius.md`, `radius.sheet`, `typography.displayHero`, `typography.bodyRegular`, `layout.screenEdge`.
- **Alternatives**: The Figma code names 1:1 for colors too (`colors.ink`, `colors.btn`, `colors.hl`), the first decision.
- **Why**: The Figma code names of the colors are abbreviations (`btn`, `hl`, `honeyL`) that follow neither Kotlin nor Material 3 conventions. Figma stays unchanged.
- **Depends on**: D7
- **Changed**: 2026-12-27, for colors only, from the Figma code names 1:1 to Material 3 role names, at the user's request after reviewing `Colors.kt`.

### D18: Labels of icon-only buttons

- **Question**: Which accessibility labels do icon-only buttons get, given Figma has none?
- **Decision**: The Top Bar's fixed back and close buttons are labelled "Vissza" and "Bezárás" from string resources of the design system. Every other icon-only button takes its label as a required parameter from the calling feature.
- **Alternatives**: Every label, including back and close, comes from the caller.
- **Why**: not given
- **Depends on**: none

### D19: Reduced motion

- **Question**: How does the app know that the user asked for reduced motion, which Figma says makes every animation instant?
- **Decision**: A shared flag in the design system, provided through a CompositionLocal and read per platform with expect/actual: the animator duration scale on Android (0 means off), the Reduce Motion setting on iOS. The design system's own animations use it.
- **Alternatives**: Left to the first feature chunk that animates.
- **Why**: not given
- **Depends on**: none

### D20: No loading state on the Button

- **Question**: Does the design system's Button get a loading state, which the Figma Button does not have?
- **Decision**: No. The Button has only the Figma variants. While a request runs, the feature disables the button, which then shows the Disabled look (D21).
- **Alternatives**: A loading state with the spinner icon, designed in Figma first.
- **Why**: Figma has no loading variant.
- **Depends on**: none

### D21: Look of a disabled button

- **Question**: How does a disabled button look, given Figma has a single Disabled variant?
- **Decision**: Every disabled button, whatever its variant (Primary, Secondary, Honey, Danger, Text, Text Danger, Google, Apple), takes the look of the Figma Disabled variant in its own size (Default or Small) and cannot be clicked.
- **Alternatives**: Only the filled buttons (Primary, Honey, Danger) can be disabled.
- **Why**: not given
- **Depends on**: none

### D22: Bottom sheet container

- **Question**: Where is the bottom sheet itself built, which the assign, profile and notifications pages show?
- **Decision**: In the design system, as a shared Sheet on top of the Material 3 modal bottom sheet, with the Figma Sheet Handle, Shadow/Sheet, the `sheet` radius and the 250 ms slide-up. The Sheet Header stays a separate component.
- **Alternatives**: Only the Sheet Header here; the sheet itself built by `app-assign-ui`.
- **Why**: Three features use it (D2).
- **Depends on**: D2, D3

### D23: How long a Toast shows

- **Question**: How long does a Toast stay, and how does it go away, which Figma does not say?
- **Decision**: The design system gives the Toast's look and the place where it appears, on top of the Material 3 snackbar host. How long it stays and how it goes away is decided by `app-planner-ui`, the first chunk that shows one.
- **Alternatives**: The Material 3 defaults now (about 4 s, about 10 s with an action); about 4 s without an action and until tapped or swiped with one.
- **Why**: not given
- **Depends on**: D3

### D24: Closing a Dialog or a Sheet

- **Question**: How can a Dialog or a Sheet be closed apart from its own buttons?
- **Decision**: As in Material 3: a tap outside and the Android back button close both, and a Sheet also closes when dragged down. Closing this way does the same as the Dialog's cancel button or the Sheet's close button.
- **Alternatives**: The calling feature decides per use, with the Material 3 behavior as default; only their own buttons close them.
- **Why**: not given
- **Depends on**: D22

### D25: A wave runs along the Loading honey

- **Question**: Does the Loading component (the Pot Fill illustration with a caption) move?
- **Decision**: Yes. A wave runs along the honey's top from left to right, at the level Figma draws, one wave length in 1.5 seconds, evenly and without end while the loading state is shown. The Figma wave does not repeat, so the moving wave is a regular wave, twice as high as the Figma wave so that it shows (5 units on each side of level 79, one wave as long as the honey is wide, in the 120-unit illustration). Under reduced motion the honey stays still, exactly as Figma draws it, as the Figma description of Illustration/Pot Fill says. Screen readers read only the caption. The caption comes from the calling feature.
- **Alternatives**: No animation, shown still (the first decision); the level sinking almost to the bottom and rising back in 1.2 seconds (the second decision, built and then rejected by the user); the level filling from empty over and over; the top rocking side to side; a standing wave. Speeds of 1.2, 2 (built first) and 3 seconds; a wave 2.5 high (built first, too faint for the user); two shorter waves across the pot.
- **Why**: The user thinks the movement adds to the app, and preferred a wave to the rising and sinking level once they had seen it. The Figma description of Illustration/Pot Fill says the honey animates in code and stays still under reduced motion.
- **Depends on**: D19
- **Changed**: 2026-12-28, from "no animation" to a moving honey level, at the user's request after the mismatch with the Figma description of Illustration/Pot Fill was reported.
- **Changed**: 2026-12-28, from the rising and sinking level to a wave running along the top, at the user's request after seeing the first animation.
- **Changed**: 2026-12-28, the wave from 2.5 to 5 units high and from 2 to 1.5 seconds, at the user's request for a more visible wave.

### D26: Pull to Refresh behavior

- **Question**: How does pulling to refresh work, given Figma shows only a still indicator?
- **Decision**: The Material 3 pull-to-refresh handles the gesture and its threshold. The Figma indicator (the refresh icon and "Frissítés…") moves in while pulling and stays in place while the refresh runs. The icon does not spin.
- **Alternatives**: The same gesture with a spinning icon while refreshing.
- **Why**: Figma has no animation for it.
- **Depends on**: D3

### D27: The duplicate trash icon

- **Question**: What happens to "Icon/trashh", which looks almost the same as "Icon/trash"?
- **Decision**: Only "Icon/trash" is exported. "Icon/trashh" is treated as a duplicate and left out; any place that uses it gets "Icon/trash". The Figma file is not changed.
- **Alternatives**: Export both under their Figma names; check the Figma file first.
- **Why**: The two look almost the same.
- **Depends on**: D9, D17

### D28: Checking a Shopping Item

- **Question**: Which part of a Shopping Item does the user tap to check or uncheck it?
- **Decision**: The whole row works as one toggle: a tap anywhere on it checks or unchecks the item. A screen reader reads it as one checkbox with the item's name and state.
- **Alternatives**: Only the box toggles, with a 48pt touch area.
- **Why**: not given
- **Depends on**: D3

### D29: Display font

- **Question**: Which font do the Display text styles use, given that Fredoka 2.001, static and variable, has no ő, Ő, ű or Ű?
- **Decision**: Baloo 2 SemiBold, chosen by the agent at the user's request. The user allowed a one-time edit of the Figma file for it. The 11 Display styles other than the wordmarks (Clock, Hero, Hero Compact, Title, Title Compact, Sheet, Dialog, Note, Section, Button, Button Small) were switched to it on 2026-12-27, with sizes, line heights and letter spacing unchanged. Display/Wordmark and Display/Wordmark XL stay on Fredoka: they only set the logo text "csuporka", which needs neither letter, and the logo reaches the app as a vector (D9), so the app bundles no Fredoka file. The rule that Figma is read-only for the agent stays in force.
- **Alternatives**: Fredoka with the four letters added from its own o, u and double acute; Fredoka with the system font drawing the four letters; Nunito ExtraBold; Quicksand Bold; Varela Round.
- **Why**: Baloo 2 is the closest to Fredoka's full, rounded shapes among the fonts that support Hungarian.
- **Depends on**: D8

### D30: Component names

- **Question**: What are the design system composables called in code?
- **Decision**: Each one is `App` plus its Figma name, and its file has the same name: `AppButton`, `AppIconButton`, `AppToggle`, `AppPageTitle`, and so on. Field is `AppTextField` and Search Field is `AppSearchField`; the Top Bar types are `AppBrandTopBar`, `AppBackTopBar` and `AppCloseTopBar`. The Material component a composable wraps keeps its own name in the import. Decided by the user during apply, on 2026-12-27.
- **Alternatives**: The bare Figma names, with the Material component imported under an alias; a `Csuporka` prefix.
- **Why**: A bare `Field` was unclear, and the prefix keeps the app's components apart from Material's at every call site.
- **Depends on**: D7

### D31: The sheet's motion and width

- **Question**: Figma gives only "the sheet slides up in 250 ms". What is the curve, how does the sheet close, and how wide is it on a tablet, where Figma draws no sheet?
- **Decision**: It opens in 250 ms with Material 3's standard decelerate curve. It closes with Material 3's own animation. On a tablet it keeps Material 3's maximum width of 640 and is centered. Decided by the user during apply, on 2026-12-27.
- **Alternatives**: Opening and closing both in 250 ms; a linear 250 ms opening; the full screen width on a tablet.
- **Why**: Figma names only the opening; the rest stays as Material 3 does it.
- **Depends on**: D22

### D32: The Toast action's touch target

- **Question**: Figma draws the Toast action as text in a 43-high one-line toast, while the Alapok page asks for a 48 touch target. Which wins?
- **Decision**: The action is at least 48 high, so a one-line toast with an action is 48 high. A two-line toast stays 60. Decided by the user during apply, on 2026-12-27.
- **Alternatives**: Keep Figma's 43 and a smaller touch area.
- **Why**: Figma's own Alapok rule asks for 48.
- **Depends on**: D23

### D33: The scrim behind a Dialog

- **Question**: The Android dialog window can only dim in black, while Figma's scrim is ink at 42 % in light mode and black at 55 % in dark. How is it drawn?
- **Decision**: The Dialog turns off the platform's dim and draws the Figma scrim itself. The platform setting is one `expect` function with an Android and an iOS `actual`. Decided by the user during apply, on 2026-12-27.
- **Alternatives**: The platform's own dim, which is black on Android and the Compose default on iOS.
- **Why**: The scrim keeps its Figma color on both platforms.
- **Depends on**: D24

### D34: A List Row with a toggle

- **Question**: A List Row can show a toggle. Which part of the row switches it?
- **Decision**: The whole row works as one switch: a tap anywhere on it turns the setting on or off. A screen reader reads it as one switch with the row's title and state. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Only the toggle switches, and the rest of the row does nothing or has its own click.
- **Why**: The same as a Shopping Item (D28): one large touch target.
- **Depends on**: D3, D28

### D35: The 16-point end margin of list lines

- **Question**: Shopping Item, Group Header and List Row are 377 wide in Figma, so their bottom line stops 16 points before the screen's edge. Who leaves those 16 points?
- **Decision**: The component itself. The caller gives it the full width, and the component leaves 16 points free at its end, outside its line. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: The calling screen's container pads its end by 16, as the Figma descriptions say.
- **Why**: Empty State, Loading, Section Header, End Note and Link Entry also take the full width and keep their own margins, as Figma draws them 393 wide.
- **Depends on**: D3

### D36: Tapping a Link Entry

- **Question**: Which part of a Link Entry opens its link?
- **Decision**: The whole entry, at least 48 points high. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Only the underlined link text, with a 48-point touch area.
- **Why**: A larger target that is easy to hit.
- **Depends on**: D3

### D37: When the Box Mark's check draws itself

- **Question**: The Box Mark's check draws itself in 180 ms. Does it also draw when an item is already checked as it appears, for example when the list loads?
- **Decision**: Only when the state changes while it is shown. An item that appears checked shows the finished check. Under reduced motion the check is always shown at once. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Every checked item draws its check when it appears.
- **Why**: A list full of checks drawing at once on load would be busy, and says nothing new.
- **Depends on**: D19, D28

### D38: The height of a checkable Shopping Item

- **Question**: Figma's shopping screens stack 40-high Shopping Items with no gap, while the Alapok page asks for a 48 touch target and row. Which wins?
- **Decision**: A Shopping Item with a box is at least 48 high, and the whole row is its touch target. One without a box (the ingredient list of a recipe) cannot be tapped and keeps Figma's 40. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: 40-high rows, as Figma draws them, with a 40-point touch target.
- **Why**: Figma's own Alapok rule asks for 48, as for the Toast action (D32).
- **Depends on**: D28, D32

### D39: The system bars under the Bottom Nav and next to the Nav Rail

- **Question**: Figma's Bottom Nav is 88 high with the home indicator inside its bottom 18 (10 on the Small one), and the Nav Rail's 56 top padding includes the 30-high status bar. A real iPhone asks for a 34-high safe area at the bottom, Android for about 24 (gestures) or 48 (buttons). How do the two combine?
- **Decision**: Each padding is the larger of the Figma value and the system bar's inset: the bar's bottom padding is at least 18 (Small: 10), the rail's top padding at least 56. On an iPhone with a home indicator the bar is 104 high instead of 88; the rail matches Figma on an iPad. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Figma's 88 on an iPhone, with the labels 16 into the safe area, and the full inset on Android with buttons.
- **Why**: The labels never sit under the home indicator or the Android buttons, with one rule on both platforms.
- **Depends on**: D13, D16

### D40: Room for the active tab's underline

- **Question**: Figma draws the Nav Underline (6 high, 4 below the label) only under the active item, so an inactive item is shorter. Does the bar keep the room for it?
- **Decision**: Every item keeps the underline's room and draws the underline only when active. The bar stays 88 (Small: 76) high, as the Figma Bottom Nav says, whichever tab is active. On the Nav Rail, when Tervező is not active, the two items below it sit 10 lower than in Figma. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Items exactly as Figma's Nav Item, so the bar's height and the rail's items move by 4 to 10 when the tab changes.
- **Why**: Nothing jumps when the user switches tabs.
- **Depends on**: D13

### D41: Who draws the paper

- **Question**: The screens start below the status bar. If both `App()` and each screen draw the paper, the two grids are shifted against each other and a horizontal line breaks at the status bar's lower edge. Figma's grid runs on unbroken from the top of the window. Who draws the paper?
- **Decision**: Only `App()`, once under the whole window. The screens draw no background of their own; the placeholders draw only their label. Decided by the user during apply, on 2026-12-28.
- **Alternatives**: `App()` and the placeholders both draw it, with the break below the status bar.
- **Why**: The grid stays continuous, as in Figma.
- **Depends on**: D15, D16

### D42: Nav labels at a very large text size

- **Question**: At twice the default text size, "Bevásárlás" is about 150 points wide, wider than a third of a 393-point bar (131), so it is cut off or breaks. How does a nav label fit?
- **Decision**: Nav Item and Nav Pot Item labels grow with the system text size on one line, and shrink just enough to fit when they would be wider than their item. All other text keeps growing without a limit (D11). Decided by the user during apply, on 2026-12-28.
- **Alternatives**: Items as wide as their content instead of equal thirds (fits at 2×, not at the larger iOS accessibility sizes, and differs from Figma); breaking the word across two lines without a hyphen.
- **Why**: Every label stays whole on one line at any text size.
- **Depends on**: D11, D13

## Facts

- The Figma file's pages: "🍯 Design System" (`0:1`), seven screen pages (`3:2`–`3:8`), "🧪 Logó változatok" (`43:256`) — source: Figma `get_metadata` without a node.
- The Design System page has the sections Alapok (`66:813`), Icons (`5:2`), Illustrations (`5:3`), Brand (`5:4`), Actions (`5:5`), Inputs (`5:6`), Planner (`5:7`), Lists (`5:8`), Feedback (`5:9`), Navigation (`5:10`), Overlays (`5:11`), Device (`5:12`) — source: Figma `get_metadata` on `0:1`.
- Icons: 29 general icons, 6 category icons (fozelek, hus, hal, rizs, krumpli, teszta), 4 Decor symbols and a Box Mark with the states Empty, Checked and Missing; five illustrations (Pot, Basket, Bell, Pot Fill, Offline); Logo/Pot, Wordmark, Wordmark Large — source: same.
- Variables: about 26 colors (for example `ink` #3a2418, `bg` #fbf6ee, `honey` #e8a33d, `rust` #b4451f, `sage` #4f7356), spacing 0–40, radii xs 3 to full 999 (including `lg-alt` 15 and `sheet` 28), strokes 1.5 and 1.6; text styles Display (Fredoka SemiBold, 13 styles; see D29), Body and Label (Nunito SemiBold, Bold, ExtraBold), Hand (Caveat Bold); effects Shadow/Sticky, Shadow/Button, Shadow/Sheet — source: Figma `get_variable_defs` on `66:440`.
- Figma rules on the Alapok page: a 4pt grid; layout values screen edge 20, margin line 64, content inset 78, touch target and minimum row 48, list row 56, icon button 44; text-to-background contrast at least 4.5:1; large text makes rows taller and leaves the grid; motion: the check draws in 180 ms, a new day's highlight fades within 1.5 s, the sheet slides up in 250 ms, all instant under reduced motion; small phone 360pt (titles 29 and 25, chips 12.5, bottom bar 76, no home indicator), large phone 393pt (default values), tablet from 600pt (820 × 1180) with a Nav Rail instead of the bottom bar; every screen exists in three sizes, light and dark — source: Figma screenshots of `66:735` and `66:441`.
- Component use per page: Recipe Row on the assign (`3:4`) and recipes (`3:5`) pages; Day Row, Today Row, Week Break, Earlier Hint and Variety Block on the planner (`3:3`) and assign pages; Stepper only on the assign page; Tag on the planner and recipes pages; Group Header, Shopping Item and Link Entry on the planner and shopping (`3:6`) pages; Toast, Loading and Pull to Refresh only on the planner page; Field on the recipes and profile (`3:7`) pages; Dialog on the recipes and profile pages; Sheet Header on the assign, profile and notifications (`3:8`) pages; List Row on the profile and notifications pages; Toggle on no screen as a top-level instance — source: Figma `get_metadata` on `3:2`–`3:8`, instances counted by name.
- The Profil screen has no theme switch: its rows are Receptek, Értesítések, Kijelentkezés, Fiók törlése — source: Figma `get_metadata` on `3:7`.
- `:shared` already depends on `compose-material3`, `compose-components-resources`, `compose-uiToolingPreview` and `compose-material3-adaptiveNavigationSuite`; the generated `Res` class is in `com.prekogdevs.csuporka.mobile.resources` — source: `mobile/shared/build.gradle.kts`.
- Compose Multiplatform 1.13.0 and Material 3 1.13.0 — source: `gradle/libs.versions.toml`.
- `mobile/app-navigation` requires labels without icons "until `app-design-system` adds them", and placeholders that show only the tab's label — source: `openspec/specs/mobile/app-navigation/spec.md`.
- Contrast of some light-mode token pairs, computed with the WCAG formula: `ink` on `bg` 13.5, `muted` on `bg` 5.78, `faint` on `bg` 4.64, `faint` on `surface-2` 4.23, `brand` on `bg` 4.23, `sage` on `sage-bg` 4.46, `rust` on `rust-bg` 4.58, `honey-text` on `honey-bg` 5.6. Three pairs are below Figma's own 4.5:1 rule if they are used for small text — source: hex values from `get_variable_defs` on `66:440`.
- The Figma Bottom Nav shows Bevásárlás with the cart (basket) icon, Profil with the user icon, and Tervező as the Nav Pot Item: the pot logo in a dark circle raised above the bar. The active tab has a bold label with the honey Nav Underline below it; the Nav Rail shows the same items top to bottom — source: Figma screenshot of `5:10`.
- The Figma Button set has the variants Primary, Secondary, Honey, Danger, Text, Text Danger, Disabled, Google and Apple, each in Default and Small, and no loading variant — source: Figma `get_metadata` on `0:1`.
- Fredoka 2.001 (the static SemiBold and the variable font from Google Fonts) has 320 characters and no ő, Ő, ű or Ű; it does have o, u and the double acute (U+02DD, U+030B). Nunito SemiBold, Bold and ExtraBold and Caveat Bold have all Hungarian letters — source: `fontTools` on the downloaded files.
- The Figma file has 13 Display text styles, all Fredoka SemiBold until 2026-12-27. Their letter spacing is in percent (−2 % on Wordmark XL, Clock and Wordmark; −1 % on Hero and Hero Compact). No text node on the seven screen pages or the design system page uses Fredoka outside a style — source: `use_figma` reads of the text styles and of every text node on `0:1` and `3:2`–`3:8`.
- Figma versions "Before replacing Fredoka in the Display text styles" (2437648700783393987) and "Display text styles use Baloo 2 SemiBold" (2437722467373921541) mark the font change — source: `save_file_version`.
- The Figma MCP Starter plan allows 20 read calls a month; the user moved to a paid seat on 2026-12-27 — source: https://developers.figma.com/docs/figma-mcp-server/rate-limits-access/ and the user.

## Out of scope

- The components listed in D4, in their feature chunks: `app-planner-ui`, `app-recipes-ui`, `app-household-ui`, `app-notifications-ui`, `app-assign-ui`.
- The Device section (Status Bar, Home Indicator): mock-ups of the system UI, not built.
- Push Notification: a mock-up of the system notification; real notifications belong to `app-notifications-ui`.
- The "🧪 Logó változatok" page: experiments, not used.
- Feature screens and their states (feature chunks).
- A showcase screen (D6).
- An in-app theme switch (D5).
- Screenshot tests (D12).
- Any edit to the Figma file.

## Deferred

- The app icon (Android adaptive launcher icon, iOS AppIcon) and the launch screen: settled before the first production release, from a finished Figma design; until then the template icon stays. Recorded as an open question in the chunk file.
