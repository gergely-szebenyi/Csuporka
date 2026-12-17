# App recipe collection

| | |
|---|---|
| ID | `app-recipes` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-fake-api`, `app-design-system` |
| Unlocks | `app-assign` |

## Goal
Household recipe collection screen (opened from Profile), recipe detail, add/edit recipe with optional description (which may hold a link), ingredients and categories.

## In scope
- Household recipe collection screen (opened from Profile)
- Recipe detail
- Add/edit recipe; a link in the description is clickable
- Optional description, ingredient list, categories
- Unit picker for ingredient lines: the unit is chosen from the fixed list (D21 in `openspec/changes/core-domain-model/decisions.md`, `openspec/specs/contract/domain-recipe`, "Ingredient lines"). Design screen 4.5 shows a free text field and needs a picker instead
- Recipe picker component reusable by `app-assign`

## Out of scope
- Assigning recipes to days (`app-assign`)
- Profile screen itself (`app-household`)

## Builds on
- Fake recipe endpoints; design system components

## Provides
- Recipe collection route and a reusable recipe picker

## Done when
- List, add, view and edit recipes against the fake on both platforms

## Decisions from the breakdown
- The recipe collection lives under Profile per the brief

## Open questions for the deep-dive session
- Opening links in the description (in-app browser vs. external)
- Search/filter in the list
- Delete flow
- Ingredient entry UX
