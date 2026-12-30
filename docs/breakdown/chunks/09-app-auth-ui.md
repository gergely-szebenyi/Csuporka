# App sign-in UI & native SDKs

| | |
|---|---|
| ID | `app-auth-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-auth-connect` |

## Goal
Login screen and auth gate, with native Google and Apple sign-in SDKs on Android and iOS that return an ID token; session state and the auth repository interface.

## In scope
- Login screen and auth gate
- Native Google sign-in on Android and iOS
- Sign in with Apple on iOS (and on Android via the web flow if required)
- Session state and the auth repository interface
- Logout action

## Out of scope
- Exchanging the ID token for JWTs, secure token storage, refresh, authenticated HTTP pipeline (`app-auth-connect`)
- Account deletion UI (`app-household-ui`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Login screen, auth gate, provider ID tokens and the auth repository interface `app-auth-connect` implements

## Done when
- Login screen and auth gate work with test doubles on Android and iOS
- Native sign-in with Google returns an ID token on both platforms; Apple is tried before a release for the iPhone (`app-auth-ui` D11)

## Decisions from the breakdown
- Google + Apple only; no email/password
- Tokens: 15-min access, 30-day refresh
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- ~~Sign in with Apple on Android: required for v1?~~ Answered: not in this chunk; Android offers only Google until the backend has the callback (`app-auth-ui` D2)
- ~~Libraries/SDKs for each provider on each platform~~ Answered: Credential Manager, GoogleSignIn, AuthenticationServices (`app-auth-ui` D3)
- Console setup shared with `be-auth`
- ~~What the app shows while the stored session is being restored at app start~~ Answered: only the plain background (`app-auth-ui` D5)

## Notes from the bootcamp review (2026-12-28)
Reference only, not decisions.
- Example of session state and an auth gate: `SessionManager`, `SessionState`, `SessionGate` and `AppViewModel` in https://github.com/philipplackner/cardigan-mobile/tree/11-auth-boardlist-boardview-ui

## Notes from `be-auth`
- The Google Cloud project (OAuth client IDs) and the Apple Developer setup must exist before native sign-in is tried on a device; the user does them, with step-by-step help
- The provider gets the nonce's SHA-256, the backend the raw nonce (`openspec/specs/contract/api-auth-tokens`, "Sign-in is bound to a nonce")
- Apple gives the user's name to the app only at the first sign-in

## Notes from `be-profile`
- Ask both providers for the name and the email address (Google: scopes `profile` and `email`; Apple: full name and email), or the Profile screen stays empty
- Apple's name goes into the sign-in request as one text. Apple does not give it again, so keep it until a sign-in request succeeds

## Notes from `app-household-ui`
- Add the row "Kijelentkezés" (Figma 6.1, icon `out`) to `ProfileScreen`, above "Fiók törlése"
- After a deleted account, show the sign-in: `onAccountDeleted` in `AppNavigation` leads to Tervező until then
