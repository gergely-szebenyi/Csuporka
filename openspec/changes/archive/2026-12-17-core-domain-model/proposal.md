# Proposal

## Why

Every feature on backend and mobile reads and changes the same users, households, recipes, plan entries and shopping list. Without one shared set of domain rules, each feature spec would restate identity, ownership, limits and deletion rules, and the two sides could disagree. Settling them now, before the `contract` chunk, gives the contract and every feature chunk one place to refer to.

## What Changes

- Every entity has a UUID assigned by the backend. A user is identified by sign-in provider and provider user ID, so the same email via Google and Apple gives two accounts.
- All recipes, plan entries and the shopping list belong to the household. Members have equal rights. Another household's data is treated as not found.
- Concurrent changes follow last write wins; a change to deleted data fails as not found.
- Deletions are permanent. Deleting a recipe removes it from every plan day, past days included, and removes its shopping list items. When the last member deletes their account, the household and all its data are deleted.
- A solo user's personal household has no name; a shared household's name is required.
- There is one kind of recipe: a name, an optional description (which may contain a link), ordered ingredient lines and categories from a fixed set of six, stored as keys. Recipe names need not be unique.
- The shopping list holds items that came from a recipe and manual items: one line of free text each, at most 100 per household.
- Each ingredient line has a free-text quantity, a unit from a fixed list and a name, all required.
- Fixed field limits apply, and both clients and backend check them; the backend has the final say.
- The plan is made of plan entries, each with its own UUID, a date and a recipe, with at most one entry per date for now. "Today" is decided in Europe/Budapest. Entries can be added or removed from today to today + 6; past days are read-only.
- Recipes, plan entries and shopping list items carry created and updated times set by the backend in UTC.

## Capabilities

### New Capabilities
- `contract/domain-user`: A user's identity, household membership and account deletion.
- `contract/domain-household`: Household name, data ownership, member rights, concurrent changes, shared validation, and what happens when the last member leaves through account deletion.
- `contract/domain-recipe`: Recipe fields, links, categories, ingredient lines, limits and what deleting a recipe removes.
- `contract/domain-plan`: Plan entries, the one-entry-per-day rule, what "today" means, and the planning window.
- `contract/domain-shopping-list`: The household's shopping list, its items, manual items and their shared checked state.

Requirements this change adds:

- `specs/contract/domain-user/spec.md`
  - Users are identified by sign-in provider
  - Every user belongs to exactly one household
  - Account deletion is permanent
- `specs/contract/domain-household/spec.md`
  - Households have a backend-assigned identity
  - Only shared households have a name
  - Household data belongs to the household
  - Other households' data is not found
  - All members have equal rights
  - Concurrent changes resolve as last write wins
  - Field rules are checked on both sides
  - A household ends with its last member
- `specs/contract/domain-recipe/spec.md`
  - Recipe fields
  - Recipe names need not be unique
  - Links live in the description
  - Categories are a fixed set
  - Ingredient lines
  - Deleting a recipe removes its uses
- `specs/contract/domain-plan/spec.md`
  - Plan entries
  - At most one plan entry per day
  - Today is decided in Budapest time
  - Plan entries change only within the planning window
  - Removing a plan entry keeps the recipe
- `specs/contract/domain-shopping-list/spec.md`
  - Each household has one shopping list
  - Shopping list items
  - Manual items
  - Checked state is shared

This change depends on no existing `specs/contract/` requirement; none exist yet.

### Modified Capabilities
- None.

## Impact

- No code changes. The rules are implemented and tested later: Kotlin types and shared limit checks in `contract`, enforcement in the `be-*` chunks, client checks and screens in the `app-*` chunks.
- `docs/breakdown/OVERVIEW.md`, `chunks/01-contract.md`, `08-be-recipes.md` and `18-be-shopping.md` still describe separate text and link recipes; this change replaces that with one kind of recipe.
- Design screen 4.5 shows the unit as a free text field; the fixed unit list needs a picker there (`app-recipes`).
- Manual shopping list items move into the first version: `be-shopping` and `app-shopping` gain them, and the design needs a way to add them.
- Random plan generation moves into the first version (D34): `be-planner` and `app-assign` gain it, and the design needs a button and text for it. The domain rules here already allow it; generation stays inside the planning window.
- Not breaking: no specs, contract types or data exist yet.
