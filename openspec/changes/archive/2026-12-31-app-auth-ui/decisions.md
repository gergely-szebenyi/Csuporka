# Decisions: app-auth-ui

Chunk: app-auth-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent at the user's request: no decision interview, the recommended options, to be corrected later if needed.

## Summary

The app opens on a sign-in screen until the user signs in with Google or, on an iPhone or iPad, with Apple. The native SDKs give an ID token. The profile gets a logout row. The session itself is kept in memory until `app-auth-connect`.

## Decisions

### D1: One change

- **Question**: Is the chunk split?
- **Decision**: No.
- **Alternatives**: Splitting off the native SDKs.
- **Why**: The user asked for bigger steps on 2026-12-30.
- **Depends on**: none

### D2: Apple on Android

- **Question**: Figma shows both buttons. Is Sign in with Apple offered on Android?
- **Decision**: Not in this change. Android shows only the Google button.
- **Alternatives**: Apple's web flow.
- **Why**: It needs a callback in the backend on a public HTTPS address, which does not exist yet. The cost: someone who signed in with Apple on an iPhone cannot reach that account on Android.
- **Depends on**: none

### D3: SDKs

- **Question**: What talks to the providers?
- **Decision**: Android: Credential Manager with Google's `googleid` library. iOS: Google's GoogleSignIn package and Apple's AuthenticationServices, which is part of the system.
- **Alternatives**: A shared sign-in library such as KMPAuth.
- **Why**: They come from the providers, so they are maintained.
- **Depends on**: none

### D4: Trying the app without client IDs

- **Question**: The Google and Apple setup does not exist yet. How does anyone get past the sign-in?
- **Decision**: In the `local` environment, a provider without a client ID is replaced by a stand-in that signs in at once with a sample token. In `staging` and `production` a missing client ID is a failed sign-in.
- **Alternatives**: Waiting for the setup; a separate "skip" button.
- **Why**: The other chunks must stay usable, and no released build may have a way around the sign-in.
- **Depends on**: D3

### D5: While the session is being restored

- **Question**: What does the app show at start, before it knows whether the user is signed in?
- **Decision**: Only the plain background.
- **Alternatives**: The pot as a splash screen; the sign-in screen at once.
- **Why**: It takes a moment only, and the sign-in must not flash up for a signed-in user.
- **Depends on**: none

### D6: Failure and cancelling

- **Question**: What does the user see when a sign-in does not succeed?
- **Decision**: Figma 1.3's note for every failure; it goes away with the next try. Cancelling returns to the screen without a message.
- **Alternatives**: A text for each cause.
- **Why**: The user can only try again. Cancelling is their own choice.
- **Depends on**: none

### D7: Logout

- **Question**: Is logout confirmed?
- **Decision**: No. The row "Kijelentkezés" on the profile signs out at once.
- **Alternatives**: A dialog.
- **Why**: Nothing is lost, and signing in again takes two taps.
- **Depends on**: none

### D8: After a sign-out

- **Question**: What is left of the previous user's screens?
- **Decision**: Nothing. After a logout or a deleted account the sign-in shows, and the next sign-in starts on the Tervező tab.
- **Alternatives**: Returning to the last screen.
- **Why**: Someone else may sign in.
- **Depends on**: none

### D9: The privacy notice

- **Question**: Figma 1.1 links to an "Adatkezelési tájékoztató", which does not exist yet.
- **Decision**: The sentence is shown without a link until there is an address.
- **Alternatives**: A link that leads nowhere; leaving the sentence out.
- **Why**: A dead link looks broken.
- **Depends on**: none

### D10: Apple's name

- **Question**: Apple gives the name only once. Who keeps it?
- **Decision**: The sign-in hands it to the auth repository together with the token. Keeping it until a request succeeds is the real repository's task, in `app-auth-connect`.
- **Alternatives**: Storing it now.
- **Why**: There is no request that could fail yet, and the secure storage comes with that chunk.
- **Depends on**: none

### D11: Trying Apple later

- **Question**: Sign in with Apple needs a paid Apple Developer membership. Does this change wait for it?
- **Decision**: No. Only Google is tried on real accounts now, on Android and iOS. The user decided it on 2026-12-30: no payment before the app is to be released for the iPhone.
- **Alternatives**: Buying the membership now; removing the Apple button.
- **Why**: Development and the user's own iPhone work without the membership. The code for Apple is ready, and in a `local` build its button signs in with the sample account (D4).
- **Depends on**: D4

## Facts

- Texts and states: the Figma pages 1 and 6, screens 1.1-1.3 and 6.1. Frames: 1.1 `34:248`, 1.2 `34:309`, 1.3 `34:366`, dark `34:294`, `34:351`, `34:416` (`docs/design/figma-build-state.json`). The frames themselves were not opened for this plan.
- Nonce: `openspec/specs/contract/api-auth-tokens/spec.md`, "Sign-in is bound to a nonce".
- `androidx.credentials` 1.6.0 is the latest stable version (developer.android.com, 2026-12-30); `googleid` 1.2.1 is listed in Google's release notes. GoogleSignIn for iOS takes a nonce since 9.0.0 and fixes one of its bugs in 10.0.0.
- The iOS app's deployment target is 17.0, and the Xcode project has no Swift packages yet.

## Out of scope

- Exchanging the token, storing and refreshing the session: `app-auth-connect`.
- Clearing the in-memory sample data at sign-out: the repositories go away with the connect chunks.

## Deferred

- Google's client IDs: the user sets them up before the last task, the try on real accounts.
- The Apple Developer membership, the Apple capability and the first real sign-in with Apple on iOS: before the first release for the iPhone (D11). Until then a `staging` or `production` build cannot sign in with Apple.
- The address of the privacy notice: before the first release.
- Sign in with Apple on Android: before `app-staging-check`, as a change of its own with the backend's callback.
