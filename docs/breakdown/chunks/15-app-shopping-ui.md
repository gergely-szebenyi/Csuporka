# App shopping list UI

| | |
|---|---|
| ID | `app-shopping-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-shopping-connect` |

## Goal
Generate a stored shopping list from planned meals; recipe headings with ingredients, or name + description when no ingredients; manual items; check-off; regenerate.

## In scope
- Generate shopping list from planned meals
- Recipes with ingredients: heading + ingredients
- Recipes without: name, description if any
- Manual items: add a one-line text item, at most 100 per household (`openspec/specs/contract/domain-shopping-list`, "Manual items"). The design needs a way to add them
- Check off items; persisted
- Regenerate

## Out of scope
- Extracting ingredients from links (excluded)
- Real data source (`app-shopping-connect`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- The Shopping tab screen
- Shopping list repository interface `app-shopping-connect` implements

## Done when
- Generation, both display cases, manual items and check-off work with test doubles on both platforms

## Decisions from the breakdown
- Stored list with check-off, owned by the household
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- Which days the list covers (displayed 7 days? upcoming days only?)
- Regeneration when the plan changes
