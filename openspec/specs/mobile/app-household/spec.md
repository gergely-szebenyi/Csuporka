# mobile/app-household Specification

## Purpose

Defines what the Profil tab shows about the user and their household, and how a household is created, shared and joined and an account deleted.

## Requirements

### Requirement: The profile shows the user and their household
The Profil tab SHALL show the user's name, email address and sign-in provider, and a row that opens the household's recipes, without their number. In a shared household it SHALL show the household's name, the number of members and each member. A missing name SHALL read "Névtelen felhasználó", and a missing address SHALL be left out.

#### Scenario: Shared household
- **WHEN** a member of `Teszt család`, which has 3 members, opens the Profil tab
- **THEN** they see the name `Teszt család`, "3 tag" and the 3 members

#### Scenario: No name known
- **WHEN** the user's name is `null`
- **THEN** the profile says "Névtelen felhasználó"

#### Scenario: Recipes
- **GIVEN** the household has 14 recipes
- **WHEN** the user opens the Profil tab
- **THEN** the row "Receptek" shows no number, and a tap on it opens the recipes

### Requirement: What can be done depends on the household
A user in a personal household SHALL be offered to create a household and to join one, and SHALL NOT be offered to invite. A member of a shared household SHALL be offered to invite, and SHALL NOT be offered to create, join or leave a household.

#### Scenario: On their own
- **WHEN** a user in a personal household opens the Profil tab
- **THEN** they see "Háztartás létrehozása" and "Csatlakozás QR-kóddal", and no "Meghívás QR-kóddal"

#### Scenario: Member
- **WHEN** a member of a shared household opens the Profil tab
- **THEN** they see "Meghívás QR-kóddal", and nothing to create, join or leave a household

### Requirement: Creating a household
The app SHALL ask for a name of 1 to 50 characters after trimming, and SHALL NOT send any other. After success the profile SHALL show the new household. After a failure the name SHALL stay in the field and the app SHALL say that it failed.

#### Scenario: Created
- **WHEN** the user creates a household named ` Teszt család `
- **THEN** the profile shows `Teszt család`

#### Scenario: Name too long
- **WHEN** the name has 51 characters
- **THEN** the app says so and "Létrehozás" cannot be tapped

### Requirement: The invite is a QR code
The app SHALL show the household's invite as a QR code that holds `csuporka://invite/` followed by the invite code, dark on light in both themes.

#### Scenario: Invite
- **WHEN** a member taps "Meghívás QR-kóddal" and the invite code is `abc123`
- **THEN** a QR code with `csuporka://invite/abc123` and the household's name are shown

### Requirement: Scanning an invite
The scanner SHALL ask for the camera permission when it opens. Without the permission it SHALL say why the camera is needed and offer the phone's settings. A QR code that is not an invite, or whose invite does not exist, SHALL give a message, and scanning SHALL go on.

#### Scenario: Another QR code
- **WHEN** the camera sees a QR code with `https://example.com`
- **THEN** the app says that it is not a Csuporka invite, and scanning goes on

#### Scenario: No permission
- **WHEN** the user refuses the camera permission
- **THEN** the app says why it needs the camera and offers the settings

### Requirement: Joining is confirmed first
After an invite is read, the app SHALL name the household and its members, and SHALL say what moves over, whose recipe stays on a day that both planned, and that a household cannot be left. It SHALL join only when the user confirms.

#### Scenario: Confirmed
- **WHEN** the user taps "Csatlakozás"
- **THEN** the profile shows the joined household

#### Scenario: Cancelled
- **WHEN** the user taps "Mégse"
- **THEN** nothing changes

### Requirement: Deleting the account is confirmed first
The app SHALL ask before it deletes the account. It SHALL say in a shared household that the recipes stay with the others, and in a personal one that everything is deleted. If the deletion fails, the app SHALL say so and the user SHALL stay where they are.

#### Scenario: On their own
- **WHEN** a user in a personal household taps "Fiók törlése"
- **THEN** the app says that the recipes, the plan and the shopping list are deleted too

#### Scenario: Cancelled
- **WHEN** the user taps "Mégse"
- **THEN** the account is not deleted
