---
name: careful-planning
description: Use when an OpenSpec change needs its decisions.md, when a proposal, spec, design or task list hits a product or technical choice that decisions.md does not cover, or when the user says "careful planning" or asks to be interviewed about a feature or breakdown chunk before planning it.
---

# Careful planning

Settle every product and technical decision behind a change with the user, then
record the result in `decisions.md`. The user decides; you look up facts, ask,
and write down the answers. Write no proposal, spec, design, tasks or code here.

## 1. Collect what is already known

Read, in this order:

1. `docs/breakdown/OVERVIEW.md` and the matching file in `docs/breakdown/chunks/`.
   If no chunk matches, ask the user which one the change belongs to, or whether
   it stands alone.
2. The `AGENTS.md` of every build the change touches.
3. Related specs in `openspec/specs/`, starting with `openspec/specs/contract/`,
   and the `decisions.md` of related changes, including those in
   `openspec/changes/archive/`.
4. The code the change touches.

Sort what you find into three lists:

- **Settled**: the chunk's "Decisions from the breakdown", choices stated in
  `OVERVIEW.md` or `AGENTS.md`, existing specs, earlier `decisions.md` files, and
  anything the user decided in this conversation. Don't ask about these again. If
  one of them looks wrong or two of them conflict, say so and ask.
- **Facts**: anything you can look up, such as versions, existing names or current
  behavior. Look them up and keep the source. Don't ask the user for them.
- **Open**: the chunk's "Open questions for the deep-dive session", the "Global
  open questions" in `OVERVIEW.md` that affect this chunk, and every other choice
  the sources leave open.

Skill examples and library defaults are not decisions. A choice that only they
answer is open.

## 2. Ask in rounds

Some questions only make sense after another is answered: whether a shopping
list can be regenerated comes before what happens to its checked items. In each
round, ask every open question that does not depend on another unanswered one.
Then use the answers to work out the next round.

Use the AskUserQuestion tool, up to four questions per call, and make more calls
when a round has more. If the tool is not available, ask the round as a numbered
list in chat and wait for the answers.

Each question:

- settles one decision, and can be understood without reading the chat above it
- has 2–4 options that really differ, each with its consequence or trade-off
- puts your recommended option first, marked "(Recommended)", when you have a
  reason to prefer it
- offers "Decide later" only when the change can be specified without the answer

A recommendation is not an answer. An unanswered or unclear question stays open
and goes into the next round. If the user tells you to choose, choose, and record
the decision as "chosen by the agent at the user's request".

If an answer belongs to another chunk, don't go deeper into it. Record it under
"Out of scope" with the chunk's id.

## 3. Check coverage

When no questions are left, go through this list. Each topic must be decided, not
applicable, or out of scope. Ask about any that is none of these.

- Main flow, and who may trigger it
- Field limits, validation, and each error case with its error code
- Empty, loading and failed-request states (there is no offline cache)
- Household ownership: who sees and edits the data, and what joining a household
  does to it
- Dates: timezone, what "today" means, the edges of the 7-day window
- Data lifecycle: create, edit, delete, account deletion, existing data
- Differences between Android and iOS
- Text the user sees, and its language (Hungarian, English or both)
- Contract: what `contract/` gains or changes, and whether it breaks either side
- Technical choices: libraries, modules, names, configuration values
- What is tested, and at which level
- What is explicitly out of scope

## 4. Confirm, then write

1. Show a summary in chat: one line per decision, then the topics you marked as
   not applicable, deferred or out of scope.
2. Ask whether the summary is correct, with the options "Yes, record it" and
   "Change something". On a change, ask what, and go back to step 2 of this skill.
3. After a yes, write `decisions.md` in the change folder, following the template
   from `openspec instructions decisions --change "<name>" --json`. Outside a
   change, ask where to save it.

Don't create the file earlier, not even as a draft: OpenSpec treats the step as
done as soon as the file exists.

Then hand back to the workflow that started the interview.

## Reopening a finished interview

When `decisions.md` exists and a later step finds a gap, or reaches a "Deferred"
item's deadline:

1. Ask only about that point and whatever follows from it.
2. Confirm the answers with the user.
3. Add new decisions with the next free number. Never renumber. When a decision
   changes, edit it in place and add a "Changed" line with the date and the reason.
   Move settled items out of "Deferred".
4. Tell the user which files of the change are already written and no longer match.
