# Decisions: app-planner-week

Chunk: app-planner-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-29 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The Tervező tab shows the plan of the coming seven days: today on a sticky note, the other days as rows, and the variety block above them. The past days come in the next change, `app-planner-history`.

## Decisions

### D1: Two changes

- **Question**: Is the whole planner one change?
- **Decision**: No. `app-planner-week` builds the seven days from today; `app-planner-history` adds scrolling back to past days and the header and variety block that follow it (Figma 2.2).
- **Alternatives**: One change.
- **Why**: The history loads, scrolls and fails in ways of its own. The week is usable without it.
- **Depends on**: none

### D2: The hint "↑ korábbi napok"

- **Question**: Is the hint shown before past days can be reached?
- **Decision**: No. `app-planner-history` adds it.
- **Alternatives**: Showing it now, as Figma 2.1 does.
- **Why**: It would promise something that does not work.
- **Depends on**: D1

### D3: Which days are shown

- **Question**: What does the list hold?
- **Decision**: Always seven rows, from the backend's today to today + 6, also for days without an entry. The note "egy hétre előre lehet tervezni" closes it. The device clock is never read.
- **Alternatives**: none
- **Why**: `domain-plan`, "Plan entries change only within the planning window", and `api-conventions`, "The backend's clock decides today".
- **Depends on**: none

### D4: The repository

- **Question**: What does the app ask for?
- **Decision**: `PlanRepository.getPlan(from, to)` returns `Plan(today, entries)`. Without `from` and `to` it gives the planning window, because the app does not know today before the first answer. `app-planner-history` uses the dates.
- **Alternatives**: Separate calls for today and for the entries.
- **Why**: Today comes with the plan. The contract has no plan package yet; `be-planner` can still shape it, and only the later repository implementation changes.
- **Depends on**: D3

### D5: Data until the backend is connected

- **Question**: What does the app show until `app-planner-connect`?
- **Decision**: An in-memory repository with the sample recipes, laid out as in Figma 2.1. It alone uses the device's clock, in Budapest time, in place of the backend's.
- **Alternatives**: An empty plan.
- **Why**: The same solution as for the recipes; the screen can be tried with all its row types.
- **Depends on**: D4

### D6: Tapping a day

- **Question**: What does a tap do?
- **Decision**: A day with a recipe opens that recipe's details inside the Tervező tab (Figma 2.7), and back returns to the planner. An empty day looks as in Figma but does nothing and is not announced as a button until `app-assign-ui`.
- **Alternatives**: Leaving filled days without a tap too.
- **Why**: The details screen exists. The chunk leaves assigning to `app-assign-ui`.
- **Depends on**: none

### D7: Editing or deleting the opened recipe

- **Question**: What can the user do in details opened from the planner?
- **Decision**: The same as from the collection. After a deletion the user returns to the planner, which loads again.
- **Alternatives**: Read-only details.
- **Why**: Figma 2.7 is the same screen.
- **Depends on**: D6

### D8: Removing a recipe from a day

- **Question**: Does this change build the swipe and the undo of Figma 2.8 and 2.9?
- **Decision**: No. They go to `app-assign-ui`, together with the other changes of the plan.
- **Alternatives**: Here; a change of their own in wave 3.
- **Why**: The chunk's scope only shows the plan. Undo is planning the day again, which `app-assign-ui` builds.
- **Depends on**: none

### D9: The variety block

- **Question**: What do the six chips say, and who works them out?
- **Decision**: The app does, from the entries of the seven days shown. A category is covered when a planned recipe has it, otherwise missing. When none of the seven days has a recipe, all six are neutral empty boxes.
- **Alternatives**: The backend sends them.
- **Why**: Figma 2.3: something is missing only when there is a plan. The entries already carry the categories, and the block will have to follow the scroll position.
- **Depends on**: D3

### D10: A recipe over several days

- **Question**: When is a row muted as a continuation?
- **Decision**: When the day before it, in the same list, has the same recipe. The day after today counts too: if today has the same recipe, tomorrow is muted. Figma draws Sunday strong because Saturday has another recipe.
- **Alternatives**: Marking them on the backend.
- **Why**: Plan entries are single days (`domain-plan`, "Plan entries").
- **Depends on**: none

### D11: Which icon a row shows

- **Question**: A recipe can have several categories or none. Which icon stands in the row?
- **Decision**: The same rule as in the recipe rows.
- **Alternatives**: none
- **Why**: One recipe, one icon everywhere.
- **Depends on**: none

### D12: The new household

- **Question**: When are the empty days honey-coloured (Figma 2.3)?
- **Decision**: When none of the seven days has a recipe. With at least one, empty days are faint (2.1).
- **Alternatives**: Asking whether the household has ever planned anything.
- **Why**: The same condition as the neutral chips, and it needs no other request.
- **Depends on**: D9

### D13: Week break

- **Question**: What does the line between Sunday and Monday say?
- **Decision**: "Jövő hét" and the Monday-Sunday dates of that week, such as "dec. 7–13.", or "dec. 28. – jan. 3." across months. There is none when today is Monday, because the seven days are then one week.
- **Alternatives**: The dates only up to the last day shown.
- **Why**: Figma shows 7–13 although the list ends on the 11th.
- **Depends on**: D3

### D14: Title

- **Question**: What does the header show before the first answer?
- **Decision**: "Ez a hét" without a date while loading and after a failed first load; with today's date, such as "Szombat, december 5.", once the plan is there.
- **Alternatives**: The device's date, as Figma 2.5 and 2.6 suggest.
- **Why**: The app must not work out today itself (D3).
- **Depends on**: D3

### D15: Loading, failing, refreshing

- **Question**: When does the screen load, and what does a failure show?
- **Decision**: As in the recipe collection: it loads each time the screen appears, keeping the earlier plan visible; pulling down reloads; a failed first load shows Figma 2.6 with "Újrapróbálás"; a failed reload keeps the plan and shows a rust note.
- **Alternatives**: Loading only once.
- **Why**: One behavior in the whole app; other household members change the plan too.
- **Depends on**: none

### D16: Large text and screen readers

- **Question**: How do the sticky note and the rows behave?
- **Decision**: Texts wrap and the rows grow. A row is read as one: the whole date and the recipe, or "nincs recept". A chip is read as its category with "van a tervben", "hiányzik" or "még nincs terv". Tilt, tape and highlighter are decoration.
- **Alternatives**: none
- **Why**: Two-letter day names and check marks say nothing when read aloud.
- **Depends on**: none

### D17: Tablet

- **Question**: What does a wide window show?
- **Decision**: Only the planner, over the full width. The shopping list beside it (Figma `60:5094`) comes with `app-shopping-ui`, the recipe beside it (2.7) with `app-recipes-tablet`.
- **Alternatives**: An empty second column.
- **Why**: Neither second column exists yet.
- **Depends on**: none

### D18: Tests

- **Question**: What is tested?
- **Decision**: Unit tests for the days, week break, variety and date texts, and for the ViewModel; a `*UiTest` for the screen's states and taps; a navigation test for opening a recipe and coming back.
- **Alternatives**: none
- **Why**: `mobile/AGENTS.md` §6.
- **Depends on**: none

## Facts

- Figma: 2.1 `23:248`, 2.3 `25:648`, 2.4 `25:845`, 2.5 `25:1053`, 2.6 `25:1125`; dark `25:1626`, `25:1674`, `25:1697`, `25:1721`, `25:1732`; small phone `55:2769`, `55:3355`; tablet `60:5094`. The light phone frames and the light tablet frame of 2.1 were looked at on 2026-12-29.
- Components: Day Row `10:140`, Today Row `10:170`, Week Break `10:171`, Variety Chip `8:137`, Variety Block `54:648` (Compact on small phones: labels 12.5, gap 5).
- The behavior notes under the screens are in `docs/design/design.html`, `add('plan', …)`.

## Out of scope

- Past days: `app-planner-history` (D1).
- Planning, removing and undoing: `app-assign-ui` (D6, D8).
- The real data source: `app-planner-connect`.

## Deferred

None
