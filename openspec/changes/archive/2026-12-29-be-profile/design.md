# Design

## Context

Sign-in (`be-auth`) reads only the user ID from the provider's token. `AuthService.startSession` finds or creates the user in one transaction. See proposal.md for the motivation.

## Goals / Non-Goals

**Goals:**
- Sign-in keeps its behavior: the name and email can never make it fail.

**Non-Goals:**
- A general "update user" function.

## Decisions

**Contract (D4, D8).** `SignInRequestDto` gets `name: String?` as its last property. New package `.profile`: `ProfilePaths.PROFILE = "/api/profile"` and `ProfileDto(name: String?, email: String?, provider: AuthProvider)`. No limits object: the app never checks this name.

**Verifier (D3).** `ProviderTokenVerifier.verify` returns `ProviderUser(id, name, email)` instead of the bare ID, still `null` for a rejected token. The claims are read as text only when they are text; any other type counts as missing. For Apple the verifier returns no name, and `AuthService` takes the request's, so the rule sits in one place.

**Cleaning (D7).** A small pure function in `service` for each value, with unit tests. The name's limit is counted like the contract's, with `String.length`. Half a surrogate pair, which PostgreSQL cannot store either, becomes `?`.

**Storage (D2, D9).** Migration `V<time of writing>__add_user_name_and_email.sql` adds `name text null` with a check of 1–100 characters and `email text null` to `identity.users`. PostgreSQL counts an emoji as one character and Kotlin as two, so a cleaned name always passes the check.

- `UserRepository` gets `updateProfile(id, name, email)`: one update statement where a `null` leaves the column alone (`coalesce`). Sign-in calls it only when something differs from the user it has just read.
- `UserEntity` gets `@DynamicUpdate`, so `save`, which changes the household, no longer writes the other columns back with old values.

**Logs.** `User` and `ProviderUser` are printed without name and email: both override `toString`. The new endpoint logs nothing.

**Endpoint (D1).** `ProfileController` in `identity.api` reads the user of `CurrentUser.userId` through `ProfileService`. It has no codes of its own beyond the shared 401 and 500.

**Tests (D10).** `TestProviderTokens` gets `name` and `email` parameters. The race of D9 is tested in both orders with two overlapping transactions, as in `AuthConcurrencyTest`.

## Risks / Trade-offs

- [Apple's name comes unsigned, so a user can call themselves anything] → It is only displayed, and only to their own household.
- [Apple's name is lost when the first sign-in fails after Apple gave it] → The app has to keep it until a sign-in succeeds; noted in `app-auth-ui`.
- [An account deleted between the token check and the read gives 500 instead of 401] → A window of milliseconds; the next request gets 401.

## Migration Plan

Two nullable columns are added; no data has to be moved. The contract change reaches the backend and the app in the same commit.
