# App shopping list

| | |
|---|---|
| ID | `app-shopping` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-fake-api`, `app-design-system` |
| Unlocks | `app-integration` |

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

## Builds on
- Fake shopping endpoints; design system

## Provides
- The Shopping tab screen

## Done when
- Generation, both display cases and check-off work against the fake

## Decisions from the breakdown
- Stored list with check-off, owned by the household

## Open questions for the deep-dive session
- Which days the list covers (displayed 7 days? upcoming days only?)
- Regeneration when the plan changes
