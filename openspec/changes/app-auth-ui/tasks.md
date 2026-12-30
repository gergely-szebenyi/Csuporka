# Tasks

## 1. Libraries and configuration

- [x] 1.1 Add Credential Manager and `googleid`, and GoogleSignIn to the Xcode project with a pinned version. Verify that `:androidApp:assembleDebug` and the `xcodebuild` command of `mobile/AGENTS.md` pass.
- [x] 1.2 Add the client IDs to the Gradle and Xcode configuration, empty by default, and describe them in `mobile/README.md`. Verify that both platforms build with and without them.

## 2. Session and providers

- [x] 2.1 Add `AuthRepository`, its in-memory version, the nonce and its hash. Verify with unit tests on both platforms, with the hash of `abc` from the contract spec.
- [x] 2.2 Add `ProviderSignIn` for Google on Android, Google and Apple on iOS, and the stand-in. Verify with unit tests that the stand-in is chosen only in `local` without a client ID.

## 3. Screens

- [x] 3.1 Add the sign-in ViewModel and screen with previews. Verify with unit and UI tests: running, second tap, failure, cancelling, the providers of each platform, 320x640 with 200% text; and against Figma 1.1-1.3.
- [x] 3.2 Add the gate to `App`, the row "Kijelentkezés" and the way out after a deleted account. Verify with UI tests: restoring, signed out, sign-in after a logout starts on Tervező with new ViewModels, rotation keeps the place.
- [x] 3.3 Update `mobile/AGENTS.md`, the chunk files and `docs/concepts.md`. Verify that every name they mention exists.

## 4. Final checks

- [x] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-auth-ui --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.
- [ ] 4.2 After the user's Google and Apple setup, sign in with a real account: Google on Android and iOS, Apple on iOS. Verify that each gives an ID token whose nonce is the hash.
