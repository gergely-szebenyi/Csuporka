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
- Component showcase screen

## Out of scope
- Feature screens (feature chunks)

## Builds on
- Scaffolding module structure and navigation shell

## Provides
- Theme and reusable components for every feature chunk

## Done when
- Showcase renders all components in light/dark on Android and iOS

## Decisions from the breakdown
- Old design is not kept; this chunk defines the new look

## Open questions for the deep-dive session
- Brand colors, logo/icon, typography
- Dark mode required for v1?
- Accessibility targets (contrast, dynamic type)
