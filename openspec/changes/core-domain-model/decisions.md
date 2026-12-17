# Decisions: core-domain-model

Chunk: none (runs before `contract`)
Confirmed by the user on 2026-12-17.

## Summary

This change defines Csuporka's core domain rules for users, households, recipes, the plan and the shopping list. These rules stay the same whichever feature reads or changes the data: identity, ownership, field rules and limits, the planning window, deletion, timestamps and concurrent changes. It writes specs under `specs/contract/` only. Operations, API shapes, screens and the Kotlin contract types belong to later changes that build on these rules.

## Decisions

### D1: Scope

- **Question**: What should the domain change define?
- **Decision**: Only domain rules that hold whichever feature touches the data. Operations and flows (merging on join, generating the shopping list, assigning recipes to days) stay in their own chunks.
- **Alternatives**: Rules plus a glossary; rules plus operations.
- **Why**: not given
- **Depends on**: none

### D2: Spec layout

- **Question**: How are the domain specs organized under `specs/contract/`?
- **Decision**: One spec per entity: `domain-user`, `domain-household`, `domain-recipe`, `domain-plan`, `domain-shopping-list`.
- **Alternatives**: One single `domain-model` spec.
- **Why**: not given
- **Depends on**: D1

### D3: Identifiers

- **Question**: Which identifier does every entity (user, household, recipe, plan entry, shopping list item) carry?
- **Decision**: An opaque UUID assigned by the backend.
- **Alternatives**: Client-generated UUID; backend sequential number.
- **Why**: not given
- **Depends on**: none

### D4: Other households' data

- **Question**: What happens when a user references another household's recipe, plan entry or shopping list item?
- **Decision**: It is treated exactly like a non-existent ID: not found.
- **Alternatives**: A separate forbidden error.
- **Why**: not given
- **Depends on**: D3

### D5: Deletion

- **Question**: Are deletions permanent?
- **Decision**: Yes. Recipes, plan entries, shopping list items and accounts are hard-deleted and cannot be restored.
- **Alternatives**: Soft delete without restore.
- **Why**: not given
- **Depends on**: none

### D6: Deleting a planned recipe

- **Question**: What happens to plan days when a recipe planned on them is deleted?
- **Decision**: Every plan entry of that recipe is deleted, past days included.
- **Alternatives**: Past entries keep a copy of the recipe's name; recipe cannot be deleted while planned.
- **Why**: not given
- **Depends on**: D5, D12

### D7: Deleting a recipe and the shopping list

- **Question**: What happens to a deleted recipe's items on the stored shopping list?
- **Decision**: They are removed from the list at once.
- **Alternatives**: They stay until the list is regenerated; left to `be-shopping`.
- **Why**: not given
- **Depends on**: D6

### D8: Concurrent changes

- **Question**: What happens when two household members change the same data?
- **Decision**: Last write wins, with no version check. A change to an item that was already deleted fails as not found and recreates nothing.
- **Alternatives**: Version number with a conflict error on a stale change.
- **Why**: not given
- **Depends on**: D5

### D9: Link recipes

- **Question**: The breakdown names text and link recipes as two kinds, design screen 4.6 has no link type. Which holds?
- **Decision**: There is one kind of recipe. A link is pasted into the description and is made clickable where the description is shown.
- **Alternatives**: A separate optional URL field; two recipe kinds.
- **Why**: The design is the newer decision.
- **Depends on**: none

### D10: Categories

- **Question**: Are the variety categories a fixed set or editable by the household?
- **Decision**: A fixed set of six: főzelék, meat, fish, rice, potato, pasta. Adding one is a contract change.
- **Alternatives**: Editable tags.
- **Why**: not given
- **Depends on**: none

### D11: Recipes per day

- **Question**: How many recipes can a day have in the plan?
- **Decision**: At most one in the first version. Several recipes per day, each assignable to a person, are planned for a later version.
- **Alternatives**: Several recipes per day now.
- **Why**: The user wants several per day and per-person assignment later, not in the MVP.
- **Depends on**: none

### D12: Plan entries

- **Question**: Should the data model prepare for several recipes per day?
- **Decision**: Yes. Each planned recipe is a plan entry with its own UUID, a date and a recipe. The first version allows at most one entry per date.
- **Alternatives**: The date is the key and maps to one recipe.
- **Why**: Lifting the one-per-day limit later then needs no breaking change.
- **Depends on**: D3, D11

### D13: Planning window

- **Question**: On which days can recipes be planned or removed?
- **Decision**: From today to today + 6 days. Past days are read-only.
- **Alternatives**: Today to today + 7; past days editable too.
- **Why**: not given
- **Depends on**: D14

### D14: Time zone for "today"

- **Question**: Which time zone decides what "today" is (planning window, shopping list, reminders)?
- **Decision**: Always Europe/Budapest.
- **Alternatives**: The device's time zone; a time zone per household.
- **Why**: not given
- **Depends on**: none

### D15: Account identity

- **Question**: Is someone who signs in with Google and with Apple using the same email one account or two?
- **Decision**: Two accounts. An account is identified by its sign-in provider and the user ID that provider gives; email is not an identity.
- **Alternatives**: One account, linked by email.
- **Why**: not given
- **Depends on**: none

### D16: Last member deletes their account

- **Question**: What happens to a household's data when its last member deletes their account?
- **Decision**: All of the household's data (recipes, plan, shopping list) is deleted. While other members remain, the data stays with them.
- **Alternatives**: Data kept for a while.
- **Why**: not given
- **Depends on**: D5

### D17: Recipe name uniqueness

- **Question**: Must recipe names be unique within a household?
- **Decision**: No.
- **Alternatives**: Unique, case-insensitive.
- **Why**: not given
- **Depends on**: none

### D18: Field limits

- **Question**: Where are field limits set, and what are they?
- **Decision**: In the domain specs. Recipe name 1–100 characters; description 0–5000; ingredient quantity 1–20; ingredient name 1–100; at most 50 ingredients per recipe; household name 1–50.
- **Alternatives**: Limits in each feature chunk; database column size only. Stricter set (name 60, description 2000, 30 ingredients, household 30); wider set (name 200, description 10000, 100 ingredients, household 100).
- **Why**: not given
- **Depends on**: none

### D19: Ingredient quantity

- **Question**: Is an ingredient's quantity free text or a number?
- **Decision**: Free text.
- **Alternatives**: Decimal number.
- **Why**: not given
- **Depends on**: none

### D20: Required ingredient fields

- **Question**: Which fields of an ingredient line are required?
- **Decision**: Name, quantity and unit are all required.
- **Alternatives**: Name only; name and quantity.
- **Why**: not given
- **Depends on**: D19, D21

### D21: Units

- **Question**: Is the unit free text or chosen from a fixed list, and which list?
- **Decision**: A fixed list: g, dkg, kg, ml, dl, l, db, ek, tk, kk, csipet. The contract stores each unit as a key; the app shows its label.
- **Alternatives**: Free text; the same list plus gerezd, szál, fej, csomag, doboz, bögre.
- **Why**: not given
- **Depends on**: none

### D22: Ingredient order

- **Question**: Does the order of a recipe's ingredients matter?
- **Decision**: Yes. Ingredients keep the order in which they were entered.
- **Alternatives**: Sorted by name.
- **Why**: not given
- **Depends on**: none

### D23: Timestamps

- **Question**: Do entities carry created and updated times?
- **Decision**: Recipes, plan entries and shopping list items have created and updated times, set by the backend in UTC. They are not shown on screen in the first version.
- **Alternatives**: No timestamps.
- **Why**: not given
- **Depends on**: none

### D24: Household name

- **Question**: Does a solo user's personal household have a name?
- **Decision**: No. A household gets a name when it is created as a shared household; from then on the name is required.
- **Alternatives**: A default name.
- **Why**: not given
- **Depends on**: D18

### D25: Member rights

- **Question**: Do household members have different rights?
- **Decision**: No. Every member can edit and delete all household data and invite others.
- **Alternatives**: The creator is admin.
- **Why**: not given
- **Depends on**: none

### D26: No platform names in domain specs

- **Question**: May domain specs name platforms?
- **Decision**: No. They state rules only; platform details go in `specs/backend/` and `specs/mobile/`.
- **Alternatives**: Platforms may be named.
- **Why**: not given
- **Depends on**: D1

### D27: Validation

- **Question**: Do clients check field limits and required fields before sending, or only the backend?
- **Decision**: Both. Clients do not send data that breaks a domain rule; the backend's check is authoritative.
- **Alternatives**: Backend only.
- **Why**: not given
- **Depends on**: D18, D20

### D28: Testing

- **Question**: Where are the domain rules tested?
- **Decision**: In the chunks that implement them: backend integration tests in `be-*` chunks, app tests in `app-*` chunks, unit tests for shared limits in `contract`. This change writes specs only, no code.
- **Alternatives**: A shared domain test suite in the contract build.
- **Why**: not given
- **Depends on**: D1

### D29: Planning an already planned day

- **Question**: What does the backend do when a recipe is planned for a date that already has a plan entry?
- **Decision**: It rejects the request; the existing entry stays unchanged.
- **Alternatives**: Replace the existing entry.
- **Why**: Nobody overwrites another member's plan by accident. Added while writing the specs.
- **Depends on**: D8, D11, D12

### D30: Manual shopping list items

- **Question**: Can the shopping list hold items that did not come from a recipe?
- **Decision**: Yes, in the first version. An item either came from a recipe and refers to it, or was added by hand and refers to no recipe. Deleting a recipe leaves manual items unchanged. What regenerating the list does to manual items is decided in `be-shopping`.
- **Alternatives**: Recipe items only; leave it to `be-shopping`.
- **Why**: not given. Added during the spec review; the breakdown listed manual items as likely out of scope.
- **Depends on**: D7

### D31: Content of a manual item

- **Question**: What does a manual shopping list item hold?
- **Decision**: One required line of free text, 1–100 characters.
- **Alternatives**: Quantity, unit and name like an ingredient line; required name with optional quantity and unit.
- **Why**: not given
- **Depends on**: D30

### D32: Number of manual items

- **Question**: Is the number of manual items on a household's list limited?
- **Decision**: At most 100. The backend rejects the 101st.
- **Alternatives**: No limit.
- **Why**: not given
- **Depends on**: D30

### D33: Category representation

- **Question**: How are categories stored?
- **Decision**: As keys, like units (D21); the app shows each category's label.
- **Alternatives**: The Hungarian name is the stored value.
- **Why**: not given
- **Depends on**: D10, D21

### D34: Random plan generation

- **Question**: The user wants a button that fills the plan with randomly chosen recipes from the household's collection, two days per recipe, choosing for the greatest variety, and that can be pressed again until the plan fits. Is it in the first version, and how does it fit the planning window?
- **Decision**: It is in the first version. Generation stays inside the planning window (D13 is unchanged): when a recipe's second day would fall after today + 6, the recipe gets only one day. The design needs a button and a short text for it. Everything else about the operation is decided in its own chunk.
- **Alternatives**: After the first version. Widen the planning window to today + 7 for everyone; allow only generation to write today + 7.
- **Why**: not given. Added during the spec review.
- **Depends on**: D10, D12, D13, D29

## Facts

- Every user belongs to exactly one household; a solo user has a personal one. Recipes, the plan and the shopping list belong to the household. — source: `docs/breakdown/OVERVIEW.md`
- Only a user in a solo household can join another; leaving a household is not possible. — source: `docs/breakdown/chunks/19-be-households.md`
- Creating a household moves the existing recipes, plan and shopping list into it. — source: `docs/design/design.html` (screen 6.3)
- Invite QR codes do not expire. — source: `docs/design/design.html` (screen 6.4)
- When a member deletes their account and others remain, the household's recipes stay with them. — source: `docs/design/design.html` (screen 6.7)
- Removing a recipe from a day empties only that day; other days of a multi-day assignment stay, and the recipe stays in the collection. — source: `docs/design/design.html` (screen 2.8)
- Deleting a recipe needs confirmation because it cannot be undone. — source: `docs/design/design.html` (screen 4.8)
- Only the recipe name is required; ingredient lines have quantity, unit and name. — source: `docs/design/design.html` (screen 4.5)
- The shopping list is built from today's and the next 6 days' recipes, grouped by recipe; check-offs are stored and every member sees them. — source: `docs/design/design.html` (screens 5.1, 5.2)
- No offline caching and no real-time sync. — source: `docs/breakdown/OVERVIEW.md`
- Shared domain rules and field limits go in `specs/contract/`; paths, field names and types are defined by the Kotlin code in `contract/`. — source: `openspec/config.yaml`
- No specs exist yet. — source: `openspec/specs/`

## Out of scope

- Merging recipes, plan and shopping list when joining a household; invites: `be-households`.
- Generating and regenerating the shopping list, including what happens to manual items: `be-shopping`.
- Random plan generation: which days it fills, whether it replaces existing entries, saving versus preview, how variety is measured, recipes without categories, too few recipes, and the button and text in the design: `be-planner`, `app-assign`.
- The flow for assigning a recipe to consecutive days: `be-planner`, `app-assign`.
- Tokens, sessions, and Apple's hidden email and one-time name: `be-auth`.
- Language of labels for categories and units: `app-scaffolding`.
- Adding, editing and showing manual items on the shopping list screen: `app-shopping`.
- Unit picker in the recipe form (design screen 4.5 shows a free text field): `app-recipes`.
- Several recipes per day and assigning a recipe to a person: a later version.
- Empty, loading and failed-request states: the feature chunks.
- Kotlin contract types, endpoints and serialization: `contract`.

## Deferred

- Exact shape of the validation, not-found and other errors, and the error code catalogue: settle before the specs of chunk `contract`.
