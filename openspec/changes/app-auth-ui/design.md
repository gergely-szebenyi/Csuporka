# Design

## Context

`App` draws the background and `AppNavigation`. The features have the pattern: repository interface, in-memory repository, ViewModel, Root and Screen. Behavior is in the specs of this change.

## Goals / Non-Goals

**Goals:** `app-auth-connect` replaces one class, the repository.

**Non-Goals:** tokens of our own backend, in any form.

## Decisions

- `AuthRepository` holds `session: StateFlow<SessionState>` (`Restoring`, `SignedOut`, `SignedIn`), `signIn(ProviderToken)` and `signOut()`. `ProviderToken` has the provider, the ID token, the raw nonce and Apple's name (D10).
- The gate stands in `App`, above `AppNavigation`, so the tabs know nothing of it and their tests stay as they are. Any later reason for a lost session leads to the sign-in by the same way.
- The signed-in part gets its own `ViewModelStoreOwner`, cleared when it leaves for a sign-out but kept on a rotation. Otherwise the ViewModels of the previous user would live on in the activity's store (D8).
- `ProviderSignIn` is an interface with one function per attempt: it gets the hashed nonce and returns a token, `Cancelled` or `Failed`. Its platform versions come from Koin, so the ViewModel and the screen are tested with a fake.
- The nonce is made in common code from two random UUIDs, which use the system's secure random source. SHA-256 is an `expect` function: `MessageDigest` on Android, CommonCrypto on iOS.
- Android: `GetSignInWithGoogleOption`, the option for a button. It needs the activity, so the screen passes it in. Logout also calls `clearCredentialState()`.
- iOS: Apple's part is Kotlin in `iosMain`. GoogleSignIn is a Swift package, which Kotlin cannot call, so a small Swift class implements a Kotlin interface and is handed over in `initKoin` (D3).
- Client IDs are not secret, but they are the user's: they come from Gradle properties and `Config.xcconfig`, empty by default, next to the environment. The stand-in of D4 is chosen in one place, from the environment and the empty ID.

## Risks / Trade-offs

- [The real providers cannot be tried before the user's setup] → Everything else is built and tested first; the try is the last task and the only one that waits.
- [GoogleSignIn is the project's first Swift package and makes CI's iOS build download it] → It is added first, and the exact version is pinned.
- [Until `app-auth-connect` every start of the app asks for a sign-in] → One tap with the stand-in.
