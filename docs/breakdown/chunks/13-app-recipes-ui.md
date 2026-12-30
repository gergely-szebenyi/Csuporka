# App recipe collection UI

| | |
|---|---|
| ID | `app-recipes-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-assign-ui`, `app-recipes-connect` |

## Goal
Household recipe collection screen (opened from Profile), recipe detail, add/edit recipe with optional description (which may hold a link), ingredients and categories.

## Split
Four OpenSpec changes, in this order (D1 in `openspec/changes/app-recipes-ui/decisions.md`; the fourth was split off by D1 of `app-recipes-picker`):
1. `app-recipes-ui`: the collection with its search, a recipe's details with its links, deleting. It shows 14 sample recipes from memory until `app-recipes-connect`.
2. `app-recipes-form`: adding and editing a recipe with the unit picker, and the buttons that lead there.
3. `app-recipes-picker`: the recipe picker for `app-assign-ui`, and sheets as cards on a tablet. Nothing opens the picker until `app-assign-ui`.
4. `app-recipes-tablet`: list and details side by side on a tablet, before wave 3 ends. It also brings the shopping list's tablet layout and the list beside the planner (D11 in `openspec/changes/app-shopping-ui/decisions.md`).

## In scope
- Household recipe collection screen (opened from Profile)
- Recipe detail
- Add/edit recipe; a link in the description is clickable
- Optional description, ingredient list, categories
- Unit picker for ingredient lines: the unit is chosen from the fixed list (D21 in `openspec/changes/archive/2026-12-17-core-domain-model/decisions.md`, `openspec/specs/contract/domain-recipe`, "Ingredient lines"). Design screen 4.5 shows a free text field and needs a picker instead
- Recipe picker component reusable by `app-assign-ui`
- Design components only the recipes use, from the Figma file's Design System page (`app-design-system` D2, D4): Recipe Row (`app-assign-ui` reuses it), Category Option, Ingredient Row, Ingredient Header, Input Cell, Link Card

## Out of scope
- Assigning recipes to days (`app-assign-ui`)
- Profile screen itself (`app-household-ui`)
- Real data source (`app-recipes-connect`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Recipe collection route and a reusable recipe picker
- Recipe repository interface `app-recipes-connect` implements

## Done when
- List, add, view and edit recipes with test doubles on both platforms

## Decisions from the breakdown
- The recipe collection lives under Profile per the brief
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- ~~Opening links in the description (in-app browser vs. external)~~ Answered: the phone's browser, from a card and from the text (`app-recipes-ui` D10)
- ~~Search/filter in the list~~ Answered: search by name in the app, ignoring case and accents (`app-recipes-ui` D7)
- ~~Delete flow~~ Answered: a button on the details and a confirmation dialog (`app-recipes-ui` D11)
- ~~Ingredient entry UX~~ Answered: one line per ingredient, all three cells or none, the unit from a sheet (`app-recipes-form` D4, D5)
