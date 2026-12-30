# App design system & theme

| | |
|---|---|
| ID | `app-design-system` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 2 |
| Depends on | `app-scaffolding` |
| Unlocks | `app-auth-ui`, `app-household-ui`, `app-notifications-ui`, `app-planner-ui`, `app-recipes-ui`, `app-shopping-ui` |

## Goal
New visual language (old design as loose inspiration only): color/typography/spacing tokens, light/dark theme, base components (buttons, inputs, chips with check/cross states, day cards, list items, dialogs), branded Csupor nav item.

## In scope
- New visual language for Csuporka (old design only as loose inspiration)
- Tokens: color, typography, spacing, shapes; light/dark theme
- Base components: buttons, text fields, chips with check/cross state, day card, list items, dialogs, number picker for day count, empty states
- Branded, highlighted Csupor bottom-nav item
- ~~Component showcase screen~~ Dropped: components are shown only through previews (`app-design-system` D6)

## Out of scope
- Feature screens (feature chunks)

## Builds on
- Scaffolding module structure and navigation shell

## Provides
- Theme and reusable components for every feature chunk

## Done when
- Every component has a `@Preview` in light and in dark that renders on Android and iOS (`app-design-system` D6)

## Decisions from the breakdown
- Old design is not kept; this chunk defines the new look

## Changes
One OpenSpec change, `app-design-system` (decided 2026-12-27, D1): the Figma file named in `mobile/AGENTS.md` is the source of the whole look. The theme (`CsuporkaTheme`, the Figma variables as Kotlin tokens with Material 3 mapped from them, D7, D17) with light and dark (D5) and the small-phone sizes below 380dp (D10); the five static TTF fonts (D8, D29); every Figma icon, illustration and logo as a vector drawable behind `CsuporkaIcons` (D9, D27); the components of D3 in `designsystem/component`, named with the `App` prefix (D30), each with previews in light and dark (D6); the Bottom Nav and the Nav Rail replace `NavigationSuiteScaffold` (D13, D39, D40, D42); the background behind the whole app, edge to edge (D15, D16, D41); reduced motion from the system setting (D19); `*UiTest` Compose UI tests for the interactive components on an Android emulator and the iOS simulator, no screenshot tests (D12). The components only one feature uses move to the feature chunks (D2, D4).

## Open questions for the deep-dive session
- ~~Brand colors, logo/icon, typography~~ Answered: the colors, the logo and the type come from the Figma file (`app-design-system` D7, D8, D9, D29); fonts as static TTFs (D8)
- ~~Dark mode required for v1?~~ Answered: yes, following the system setting on Android and iOS, with no in-app switch (`app-design-system` D5)
- ~~Accessibility targets (contrast, dynamic type)~~ Answered: text follows the system text size with no upper limit, and rows grow with it (`app-design-system` D11); only the nav labels shrink to fit their tab (D42). Contrast is the Figma palette's; reduced motion is followed (D19)
- App icon (Android adaptive launcher icon, iOS AppIcon) and launch screen: deferred until before the first production release, from a finished Figma design; the template icon stays until then (`app-design-system`, "Deferred")
