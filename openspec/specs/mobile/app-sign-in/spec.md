# mobile/app-sign-in Specification

## Purpose

Defines when the app asks the user to sign in, what they see while signing in with a provider and when it fails, and how they sign out.

## Requirements

### Requirement: Without a session the app shows only the sign-in
The app SHALL show the sign-in screen, without tabs, whenever nobody is signed in. While it does not know yet whether someone is, it SHALL show neither the sign-in nor the tabs.

#### Scenario: Nobody is signed in
- **WHEN** the app starts and there is no session
- **THEN** the sign-in screen is shown and no tab is visible

#### Scenario: Session still being restored
- **WHEN** the app starts and has not finished restoring the session
- **THEN** neither the sign-in screen nor a tab is visible

### Requirement: The providers depend on the platform
The sign-in screen SHALL offer Google and Apple on iOS, and only Google on Android.

#### Scenario: Android
- **WHEN** the sign-in screen is shown on Android
- **THEN** "Folytatás Google-fiókkal" is there and "Folytatás Apple-fiókkal" is not

#### Scenario: iOS
- **WHEN** the sign-in screen is shown on iOS
- **THEN** both buttons are there

### Requirement: One sign-in runs at a time
While a sign-in runs, the tapped button SHALL say "Bejelentkezés…", and no button SHALL start another one.

#### Scenario: Second tap
- **WHEN** a Google sign-in is running and the user taps either button
- **THEN** no second sign-in starts

### Requirement: A successful sign-in opens the app
After a successful sign-in the app SHALL show the Tervező tab, whatever was open before an earlier sign-out.

#### Scenario: Sign-in after a logout on the profile
- **GIVEN** the user logged out on the Profil tab
- **WHEN** they sign in again
- **THEN** the Tervező tab is selected and shows its first screen

### Requirement: A failed sign-in can be repeated
When a sign-in fails, the app SHALL stay on the sign-in screen and say that it did not succeed. The message SHALL disappear when the next sign-in starts.

#### Scenario: Provider fails
- **WHEN** the provider gives no token because of an error
- **THEN** the screen says "A bejelentkezés nem sikerült. Ellenőrizd az internetkapcsolatot, és próbáld újra." and the buttons work again

### Requirement: Cancelling is not a failure
When the user closes the provider's window, the app SHALL return to the sign-in screen without a message.

#### Scenario: Window closed
- **WHEN** the user closes the provider's window without choosing an account
- **THEN** the sign-in screen shows no message and the buttons work again

### Requirement: The user can log out
The Profil tab SHALL have a row "Kijelentkezés" that signs the user out at once, without a question.

#### Scenario: Logout
- **WHEN** the user taps "Kijelentkezés"
- **THEN** the sign-in screen is shown

### Requirement: A deleted account ends in the sign-in
After the account is deleted, the app SHALL show the sign-in screen.

#### Scenario: Account deleted
- **WHEN** the user confirms the deletion and it succeeds
- **THEN** the sign-in screen is shown

### Requirement: Released builds have no way around the provider
Only a build for the `local` environment SHALL accept a sign-in without a real provider, and only for a provider that has no client ID.

#### Scenario: Staging without a client ID
- **WHEN** a `staging` build has no Google client ID and the user taps "Folytatás Google-fiókkal"
- **THEN** the sign-in fails

### Requirement: Large text keeps the sign-in usable
At the largest system text size and on a 320dp wide screen, every button and text of the sign-in SHALL be readable and reachable, by scrolling if needed.

#### Scenario: Large text on a small phone
- **GIVEN** a 320x640dp window and 200% text
- **WHEN** the sign-in screen is shown
- **THEN** the user can reach and tap every button
