# Decisions: improve-test-quality

Chunk: none (test quality before wave 4)
Requested by the user on 2027-01-01. No interview was held: the agent chose the recommended options, as the user asked for in general, and the user can change them before the work starts.

## Summary

The tests of `contract/` and the app's logic get stronger where the coverage and mutation reports show a gap. The reports also stop counting code that no host test can check. The approach follows the bootcamp's. No product behavior changes, and no minimum score becomes a rule.

## Decisions

### D1: Scope

- **Question**: Which code is covered?
- **Decision**: `contract/` and the logic of `mobile/`, with extra care for `auth` in both. Not `backend/`.
- **Alternatives**: add mutation testing to the backend first
- **Why**: `mutationReport` exists only in these two builds, and the backend's line coverage is already high. Its own sign-in code has no mutation score.
- **Depends on**: none

### D2: Goal numbers

- **Question**: Where are the goal numbers recorded?
- **Decision**: Nowhere in the repository. The user gave them for this one piece of work.
- **Alternatives**: a default `mutation.minScore`; a rule in `AGENTS.md`
- **Why**: the user's explicit request
- **Depends on**: none

### D3: Order of work

- **Question**: What comes first, the reports or the tests?
- **Decision**: First the reports are cleaned as in D4 and D5 and measured again, then the tests are written. The result names the effect of the two steps separately.
- **Alternatives**: only write tests
- **Why**: otherwise a better score could come from leaving code out, and nobody would see it.
- **Depends on**: D4, D5

### D4: Getters

- **Question**: How are the mutants in property getters handled?
- **Decision**: They stay in the report. Tests detect them by reading the properties where they check behavior: the fields of a decoded DTO, the fields of a ViewModel's state. There are no tests only for getters.
- **Alternatives**: a PIT filter that drops plain getters
- **Why**: bootcamp pattern; it hides less code and the tests check each field.
- **Depends on**: none
- **Changed**: 2027-01-01, was the filter; changed after reading the bootcamp's `14-test-suite-improvements` branches.

### D5: Code the host tests can't run

- **Question**: What else is left out?
- **Decision**: From both reports: Android's own sign-in and notification classes. From the mutation report only: the bodies of `inline` functions, whose callers run their own copy, and local functions inside composables. Preview samples move to `*Previews.kt` files, which both reports leave out. Pure logic in a UI file, such as `middleRow` in `TimeWheel.kt`, stays in and gets a test.
- **Alternatives**: leave them in and accept a lower number; a list of class names for everything
- **Why**: bootcamp pattern: rules instead of names, so new code needs no change in the build.
- **Depends on**: none
- **Changed**: 2027-01-01, rules for inline and local functions and the preview files added from the bootcamp.
- **Changed**: 2027-01-01, Android's own classes are left out by their name, which starts with `Android`. Only the previews of `PlannerRows.kt` needed a file of their own; the other previews are in files that are left out already.

### D6: Waiting test doubles

- **Question**: How are the `suspend` calls tested?
- **Decision**: With the doubles' existing `hold`, extended to the doubles that lack it, tests let a call wait and then finish, as a network call does.
- **Alternatives**: ignore these mutants
- **Why**: the doubles mostly answer at once, so nothing checks what happens after a wait.
- **Depends on**: none

### D7: Mutants no test can detect

- **Question**: What happens to a mutant that changes nothing a user or caller can notice?
- **Decision**: If the code is redundant, it is simplified with the same behavior, and listed separately for the user. Otherwise the mutant stays and the final report names it with the reason. In sign-in and other security code a check is removed only with a test that shows it is redundant. All scores are the raw numbers of the report; when only such mutants are left, the work stops even if a goal is missed.
- **Alternatives**: change only tests; write tests for every mutant
- **Why**: bootcamp pattern, with the safety rule from its review.
- **Depends on**: none
- **Changed**: 2027-01-01, simplifying redundant code is now allowed.

### D8: Bugs found on the way

- **Question**: What if a new test shows a bug?
- **Decision**: The work stops at that point and the user decides about the fix.
- **Alternatives**: fix it in this change
- **Why**: this change promises no change in behavior.
- **Depends on**: none

### D9: Reading inline functions

- **Question**: How does the filter know which functions are `inline`?
- **Decision**: From the Kotlin metadata in the class file, with `kotlin-metadata-jvm` in the Kotlin version of the catalog. It is used only by `mutation-testing/`, never by the app.
- **Alternatives**: a list of names
- **Why**: bootcamp pattern; nothing else in the bytecode marks them.
- **Depends on**: D5

## Facts

Measured on 2027-01-01, before the change:

- Line coverage: app logic 86.9%, backend 96.5%. In `contract/` PIT reported every line of the mutated classes as covered.
- Mutation score: `contract/` 59.0% of 61; app 69.5% of 979; `auth` in the app 52.7% of 55; `auth` in `contract/` 72.7% of 11.
- The app's weakest packages with logic are `notifications`, `auth`, `network` and `profile`.
- Of the app's 299 undetected mutants, a rough sorting by source line gives about 62 in getters, 45 in lines inlined into their callers, 27 in the return of `suspend` lambdas and 12 in Android's own code.
- The models are the `14-test-suite-improvements` branches of the bootcamp's `cardigan-mobile` and `cardigan-backend` repositories.
- In the backend's `common`, `identity` and `recipes`, about 45 tests are plain and 64 start Spring, among them all of `AuthServiceTest`. No controller has a plain test.

## Out of scope

- PIT and new unit tests in the backend, which would be a change of its own, a CI step, a minimum score and new UI tests.

## Deferred

None
