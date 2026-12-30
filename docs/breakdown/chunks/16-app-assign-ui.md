# App assign recipe to days UI

| | |
|---|---|
| ID | `app-assign-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 4 |
| Depends on | `app-planner-ui`, `app-recipes-ui` |
| Unlocks | `app-planner-connect` |

## Goal
Tapping an empty day opens the recipe picker, then asks for the number of consecutive days and assigns, respecting the planning limit; planner and chips refresh.

## In scope
- Tap an empty day → recipe picker
- Ask number of consecutive days
- Assign and respect the planning limit
- Refresh planner and chips after assignment
- Removing the recipe from one day by swiping its row, with undo (Figma 2.8 and 2.9; D8 in `openspec/changes/app-planner-week/decisions.md`)
- Random plan generation (D34 in `openspec/changes/archive/2026-12-17-core-domain-model/decisions.md`): a button that fills the plan from the household's recipes and can be pressed again until the plan fits. The design needs the button and a short text for it
- Design components only the assignment uses, from the Figma file's Design System page (`app-design-system` D2, D4): Stepper and the day-count picker

## Out of scope
- Replacing an assigned meal in one step (not in brief)
- Real data source (`app-planner-connect`)

## Builds on
- Planner screen from `app-planner-ui`; recipe picker from `app-recipes-ui`

## Provides
- Complete planning flow

## Done when
- Assign flow and random plan generation work with test doubles, including limit enforcement

## Decisions from the breakdown
- Flow defined by the brief: picker, then consecutive-days prompt
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- Max selectable days when near the limit
- Behaviour when a later day in the range is already filled
- Random plan generation: which days it fills, whether it replaces existing entries, saving vs. preview, how variety is measured, recipes without categories, too few recipes
