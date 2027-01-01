# Design

## Context

See `proposal.md` for the reason and `decisions.md` for the choices. The app's tests replace repositories with hand-written doubles, and ViewModel tests use `UnconfinedTestDispatcher`.

## Goals / Non-Goals

**Goals:** each listed gap has a test that fails when the code is wrong.

**Non-Goals:** new test libraries, a different test structure.

## Decisions

- `mutation-testing/pitest-filters` gets our own filters: one for Compose UI code, which also drops local functions (`<composable>$<name>`), and one for inline functions, which matches by JVM signature, so that an overload that is not inline stays in (D5, D9). Both also drop the classes declared inside such functions. Each has unit tests. Metadata the filter can't read fails the run with the class name.
- The filter jar is used in both builds.
- The Android classes and `*Previews` files of D5 are listed in `MutationTarget.MOBILE` and in the Kover filter, with the same names.
- New tests go into the existing test class of the code. New files are made only for `ScannerViewModel`, `ReminderViewModel` or `Result` cases that have no fitting class.
- A double waits on its `hold` (`CompletableDeferred`); the test checks the state while it waits and after it completes (D6).
- A test for a stopped reload starts a load that waits, starts a second one, completes both and expects the second answer.
- New tests are in `commonTest`, so they also have to pass on the iOS simulator.
- Timeouts are checked through the client's configuration or `MockEngine` request data, never by waiting.

## Risks / Trade-offs

- [Leaving code out makes the score look better without better tests] → both effects are measured and reported separately (D3).
- [Some `suspend` mutants can't be detected] → they are listed by kind (D7); `auth` is small, so a few of them move its score a lot.
- [Mutants that time out count as detected] → known from `mutation-testing`, unchanged.
- [A mutant that looks undetectable may hide a missing test, and simplifying would then remove a real check] → the rule for security code in D7.
