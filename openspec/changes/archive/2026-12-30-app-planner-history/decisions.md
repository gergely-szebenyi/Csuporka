# Decisions: app-planner-history

Chunk: app-planner-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent on 2026-12-30 at the user's request: no decision interview, the recommended options, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The planner can show the days before today, a week at a time, as far back as the user wants. The header and the variety block stay above the list and follow the days on the screen.

## Decisions

### D1: How the user reaches past days

- **Question**: Pulling down at the top refreshes (Figma 2.4), and scrolling up is meant to show past days (2.2). Both are the same movement. Which one wins?
- **Decision**: Pulling down refreshes. "↑ korábbi napok" is a button at the top of the list: a tap adds the seven days before the oldest one, and they are on the screen at once. From there the user scrolls freely.
- **Alternatives**: Loading more days by scrolling, with refresh only from today; a refresh button instead of pulling.
- **Why**: Refresh keeps working the same way everywhere, a screen reader can use a button, and nothing loads endless empty weeks by accident. After a tap the screen is exactly Figma 2.2.
- **Depends on**: none

### D2: How much a tap loads

- **Question**: How many days come at once?
- **Decision**: Seven, from the oldest shown day minus seven to the day before it. There is no limit to how often it can be tapped.
- **Alternatives**: A month at a time; stopping where the plan begins.
- **Why**: Figma 2.2 shows seven. The app does not know when the household began to plan.
- **Depends on**: D1

### D3: What the header follows

- **Question**: What do the title and the chips say while the user scrolls?
- **Decision**: They stay above the list. While the first day on the screen is today or later: "Ez a hét", today's date and the chips of the planning window. While it is a past day: "Korábbi napok", the dates of the seven days from it, such as "nov. 28. – dec. 4.", and the chips of those seven days. At the end of a scrolled list it is always the first, because on a high screen a past day can still be visible there.
- **Alternatives**: A header that scrolls away with the days.
- **Why**: Figma's note: the chips always follow the seven days on the screen.
- **Depends on**: none

### D4: Small windows and large text

- **Question**: The fixed header can take most of a small window. What then?
- **Decision**: When the window is lower than 560dp at the user's text size (height divided by the text scale), the header scrolls away with the list.
- **Alternatives**: Always fixed; always scrolling.
- **Why**: The days are the point of the screen, so they need room.
- **Depends on**: D3

### D5: Week breaks among past days

- **Question**: What stands between two weeks?
- **Decision**: Before the Monday of the current week "Ez a hét" with its dates, before the week after it "Jövő hét", before last week's "Múlt hét", and before older ones only the dates. Never before the first day of the list.
- **Alternatives**: Dates only.
- **Why**: Figma 2.2 and 2.1; the older ones have no short name.
- **Depends on**: none

### D6: A past day

- **Question**: How does it look and what does a tap do?
- **Decision**: Faint, never muted as a continuation, "nem volt tervezve" when empty. A day with a recipe opens it, as in the coming week.
- **Alternatives**: Past days without a tap.
- **Why**: Figma 2.2. Looking up what was cooked is the reason to scroll back.
- **Depends on**: none

### D7: Loading and failing

- **Question**: What does the user see while past days load, and when they do not come?
- **Decision**: The button is replaced by "Betöltjük a korábbi napokat…"; the rest of the screen stays usable. After a failure the button is back, with a rust note below it: "Nem sikerült betölteni a korábbi napokat."
- **Alternatives**: A dialog or a toast.
- **Why**: The message belongs where the days would appear, and the same button tries again.
- **Depends on**: D1

### D8: Reloading

- **Question**: What happens to loaded past days when the plan reloads?
- **Decision**: They reload too, in one request from the oldest shown day to yesterday, after the planning window. If either fails, everything stays as it was, with the note about the failed refresh.
- **Alternatives**: Dropping them; keeping them unchanged.
- **Why**: A deleted recipe also leaves past days (`domain-recipe`, "Deleting a recipe removes its uses"). Dropping them would move the screen under the user.
- **Depends on**: D2

### D9: Sample data

- **Question**: What do past days show until `app-planner-connect`?
- **Decision**: The seven days of Figma 2.2 before today; older ones are empty.
- **Alternatives**: none
- **Why**: Every kind of past row can be tried.
- **Depends on**: none

## Facts

- Figma: 2.2 `25:402`, dark `25:1649`, small phone `55:3053`, tablet `60:5514` and `60:5718`; Earlier Hint `10:176` (Hand/Small, faint, padding 16 above, 6 below, 78 at the start). `25:402` was looked at on 2026-12-30.
- `openspec/specs/contract/api-conventions/spec.md`, "Lists are returned whole": the longest allowed range is defined by the feature that serves it, here `be-planner`.
- `openspec/specs/contract/domain-plan/spec.md`: past dates are read-only and stay readable.

## Out of scope

- The real data source: `app-planner-connect`.
- The longest range of one request: `be-planner`, which must allow D8.

## Deferred

None
