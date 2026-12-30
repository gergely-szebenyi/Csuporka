# Proposal

## Why

The app has no sign-in, so it cannot know whose household it shows. `app-auth-connect` and every other connect chunk wait for it.

## What Changes

- Add the sign-in screen (Figma 1.1-1.3) and show it until the user is signed in.
- Sign in with Google on Android and iOS and with Apple on iOS, through the native SDKs, bound to a nonce.
- Add the row "Kijelentkezés" to the profile, and show the sign-in after a logout or a deleted account.
- Keep the session in memory for now, with stand-in providers in `local` builds without client IDs.

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-sign-in`: when the app asks for a sign-in, how signing in succeeds, fails or is cancelled, and how the user signs out.

### Modified Capabilities

- `mobile/app-navigation`: the tabs and the start on Tervező apply to a signed-in user.

## Shared Specs

The change implements the app's side of `specs/contract/api-auth-tokens/spec.md`, requirement "Sign-in is bound to a nonce" (creating the nonce and giving its hash to the provider). It prepares "The app signs out at once on logout", which `app-auth-connect` completes. It changes nothing in them.

## Impact

- **Code**: a new package `.auth`, `App`, `AppNavigation`, `Koin`, `.profile`.
- **Platform**: `mobile/iosApp` (Swift package, URL scheme, Apple entitlement), `gradle/libs.versions.toml`, `mobile/shared/build.gradle.kts`.
- **Docs**: `mobile/AGENTS.md`, `mobile/README.md`, `docs/breakdown/chunks/` 09, 17 and the staging check, `docs/concepts.md`.
- No change in `contract/` or `backend/`.
