# Tasks

Run `./gradlew mutationReport` in the build a task touches. "Detected" means that the named mutants are no longer listed as survived or not covered. A bug found by a test stops the work (D8).

## 1. Reports

- [x] 1.1 Write our own Compose filter in place of the one copied from the bootcamp, with local functions in composables (D5). Verify with its unit tests: a composable, its lambdas, local functions and enclosed classes are dropped; a function whose name only starts the same stays.
- [x] 1.2 Add the filter for inline functions (D9). Verify with its unit tests, including an overload that is not inline, and that `map`, `onSuccess` and `onFailure` in `Result.kt` are no longer in the report.
- [x] 1.3 Leave out Android's own classes and move the preview samples to `*Previews.kt` files (D5). Verify that `middleRow` and every ViewModel are still in both reports, and that the previews still compile.
- [x] 1.4 Measure both builds again, before any new test. Verify that the new numbers are noted for the final report (D3).

## 2. Sign-in

- [x] 2.1 App: test signing in and forgetting the account while the SDK waits, the answers of `InMemoryAuthRepository`, and a provider that is missing from the client IDs. Verify that the mutants in `ProviderSignIn.kt`, `InMemoryAuthRepository.kt` and `SignInViewModel.kt` are detected, except those of D7.
- [x] 2.2 `contract/`: check each field of the decoded sign-in DTOs (D4). Verify that no mutant of `contract.auth` is left undetected.

## 3. Network

- [x] 3.1 Test the edges 499, 500, 599 and 600 of an unreadable error, the connect and socket timeouts, query parameters, and the bodies of POST and PUT. Verify that the mutants in `ErrorMapping.kt`, `HttpClientFactory.kt` and `ApiClient.kt` are detected, except those of D7.

## 4. Notifications and profile

- [x] 4.1 Notifications: test that a reload stops the earlier one, that a failed save goes back to the last saved settings, that of two quick changes the later one counts, the reminder when the settings can't be loaded, and `middleRow`. Verify that the mutants on those lines are detected.
- [x] 4.2 Profile: test that a second tap does not delete the account twice, that a reload stops the earlier one, joining without an invitation, a failed part of the profile, and the error kept during a refresh. Verify that the mutants on those lines are detected.
- [x] 4.3 Invitations: test the scanner's repeated unknown code and an invite when the household can't be loaded. Test the answers and the conflict of `InMemoryAccountRepository`. Verify that the mutants on those lines are detected.

## 5. Recipes, shopping and planner

- [x] 5.1 Recipes: test that a reload of the details stops the earlier one, saving before the recipe is loaded, unique line keys, a line with only a quantity or only a name, a server error for an unknown field, and the edges in `DescriptionLinks.kt`. Verify that the mutants on those lines are detected.
- [x] 5.2 Shopping: test removing with nothing checked, a second removal while one runs, removing while a check mark is being saved, a failed check, and a list that can't be built because the plan or a recipe fails. Verify that the mutants on those lines are detected.
- [x] 5.3 Planner and domain: test a past entry dated today, loading earlier days while a reload runs, a failed recipe load in `InMemoryPlanRepository`, and a character outside the alphabet in `HungarianOrder.kt`. Verify that the mutants on those lines are detected.

## 6. Contract

- [x] 6.1 Check each field of the other decoded DTOs (D4). Verify that no getter is left undetected.
- [x] 6.2 Test the remaining survivors in `FieldErrors.kt` and `InstantSerializer.kt`. Verify that they are detected or listed under D7.

## 7. Integration check

- [x] 7.1 Go through the survivors left in both builds (D7). Verify that each is detected, gone with its redundant code, or on the list with a reason.
- [x] 7.2 Run `./gradlew build` in `contract/` and `mobile/`, and the plugin's tests. Verify that all pass.
- [x] 7.3 Run `coverageReport` and `mutationReport`, and give the user the numbers before the change, after group 1 and at the end, with the simplified code and the mutants left. Verify that no goal number is in the repository (D2).
