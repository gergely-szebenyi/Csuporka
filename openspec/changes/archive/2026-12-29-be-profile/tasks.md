# Tasks

## 1. Contract

- [x] 1.1 Add `name` to `SignInRequestDto`, and `ProfileDto` and `ProfilePaths` in `.profile`, with KDoc; extend `AuthDtoTest` (name given, `null`, missing) and `AuthValidationTest` ("Any name"), add `ProfileDtoTest` and `ProfilePathsTest`; update `contract/AGENTS.md` §2 and §4; verify `./gradlew build` passes in `contract/`, iOS targets included

## 2. Storage

- [x] 2.1 Write the migration, extend `User`, `UserEntity` (`@DynamicUpdate`) and the mappers, and add `UserRepository.updateProfile`; replace the test of the stored columns, and test saving with and without name and email and that `null` leaves a value alone; verify `./gradlew :identity:test` passes

## 3. Sign-in

- [x] 3.1 Let `ProviderTokenVerifier` return `ProviderUser` and give `TestProviderTokens` a name and an email; test both claims present, missing and of a wrong type for both providers; verify the tests pass
- [x] 3.2 Add the cleaning functions with unit tests for every scenario of "Names and email addresses are cleaned before they are stored"; verify they pass
- [x] 3.3 Store and update both values in `AuthService`; test every scenario of "Sign-in updates the name and email address" and "Account created before names were stored"; verify they pass
- [x] 3.4 Test "Household change during a sign-in" in both orders with overlapping transactions; verify it passes, and that it fails without `@DynamicUpdate`

## 4. Endpoint

- [x] 4.1 Add `ProfileService` and `ProfileController`; add `ProfileEndToEndTest`: both providers, `null` values, no token (401), two users who each see only themselves; extend `ApiSchemaEndToEndTest`; extend the log test of `AuthEndToEndTest` with the name and `toString` of both types; verify `./gradlew :app:test` passes

## 5. Documentation and full check

- [x] 5.1 Update `backend/AGENTS.md` §3; close the Apple question in chunk 07; add notes to chunks 09 (scopes for name and email, keep Apple's name until a sign-in succeeds), 10 (name and email may be missing), 17 (the request's name) and 21 (members' names are stored); add the new concepts to `docs/concepts.md`; verify the text matches the code
- [x] 5.2 Run `./gradlew build` in `backend/`, and `./gradlew :shared:testAndroidHostTest` in `mobile/`; verify both pass
- [x] 5.3 After the user approves the commit and the push, verify with `gh run view` that the contract, backend and mobile workflows pass

## Workflow follow-up

- Archive the change after `be-auth` and sync its specs.
