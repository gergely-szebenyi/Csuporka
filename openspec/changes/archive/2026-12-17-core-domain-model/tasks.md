# Tasks

## 1. Spec review

- [x] 1.1 Review the five specs in `specs/contract/domain-*` against `decisions.md` with the user; record any change as a new decision in `decisions.md` and update the spec. Verify: the user approves the specs.
- [x] 1.2 Run `openspec validate core-domain-model --strict`. Verify: it reports the change as valid.

## 2. Breakdown documents

- [x] 2.1 In `docs/breakdown/OVERVIEW.md`, `docs/breakdown/chunks/01-contract.md`, `08-be-recipes.md` and `18-be-shopping.md`, replace text and link recipes with one kind of recipe whose link lives in the description (D9). Verify: `grep -rniE "link recipe|text/link|recipe kinds" docs/breakdown` finds nothing.
- [x] 2.2 In `docs/breakdown/chunks/13-app-recipes.md`, add that the unit is chosen from the fixed list (D21), so design screen 4.5 needs a unit picker instead of a free text field. Verify: the chunk file names the unit picker and D21.
- [x] 2.3 In `docs/breakdown/chunks/01-contract.md` and `docs/breakdown/OVERVIEW.md`, mark the open questions this change settles as answered, with a pointer to the spec: time zone for "today" (D14, `domain-plan`) and how categories are represented (D10, `domain-recipe`). Verify: both questions point to the spec and are no longer listed as open.
- [x] 2.4 In `docs/breakdown/OVERVIEW.md`, add one line under "Structural approach" saying that the shared domain rules live in `openspec/specs/contract/domain-*` and that every chunk builds on them. Verify: the line is present and names the five specs.
- [x] 2.5 Move manual shopping list items into the first version (D30–D32): add them to the "In" list of `docs/breakdown/OVERVIEW.md` and to "In scope" of `chunks/14-app-shopping.md` and `chunks/18-be-shopping.md`; remove "Manual extra items (likely out of scope)" from chunk 14; add to chunk 18's open questions what regeneration does to manual items; note in chunk 14 that the design needs a way to add them. Verify: `grep -rn "Manual extra items" docs/breakdown` finds nothing and both chunks list manual items in scope.
- [x] 2.6 Add random plan generation to the first version (D34): add it to the "In" list of `docs/breakdown/OVERVIEW.md` and to "In scope" of `chunks/15-be-planner.md` and `chunks/16-app-assign.md`, with the open questions from `decisions.md` "Out of scope", and note in chunk 16 that the design needs a button and text for it. Verify: both chunks list random plan generation in scope with its open questions.

## Workflow follow-up

- Archive the change after the user approves it, so the specs move to `openspec/specs/contract/domain-*`.
- Then start the `contract` chunk; settle the deferred error shapes and error code catalogue there, before its specs.
