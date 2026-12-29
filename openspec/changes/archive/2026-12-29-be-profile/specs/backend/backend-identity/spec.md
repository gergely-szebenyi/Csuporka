# Spec Delta

## ADDED Requirements

### Requirement: Only the name and email address are stored as personal data
Beyond the provider identity, the backend SHALL store a user's name and email address, as `specs/contract/domain-user/spec.md`, requirement "A user may have a name and an email address", defines, and no other personal data from a provider's token.

#### Scenario: Stored user columns
- **WHEN** the users table is inspected
- **THEN** its columns are the UUID, provider, provider user ID, household, creation time, name and email address only

#### Scenario: Account created before names were stored
- **GIVEN** a user stored without a name and an email address
- **WHEN** they sign in with a Google token that has both
- **THEN** the same account now has both

### Requirement: Names and email addresses are cleaned before they are stored
The backend SHALL remove control characters from a received name and email address and cut the whitespace at both ends; a value that is then empty SHALL count as missing. A name longer than 100 characters SHALL be shortened to at most 100 without splitting a surrogate pair. None of these SHALL make a sign-in fail.

#### Scenario: Very long name
- **WHEN** an Apple sign-in sends a name of 150 letters
- **THEN** the sign-in succeeds and the first 100 letters are stored

#### Scenario: Emoji at the limit
- **WHEN** an Apple sign-in sends a name of 99 letters followed by one emoji
- **THEN** the sign-in succeeds and the 99 letters are stored

#### Scenario: Null character
- **WHEN** an Apple sign-in sends the name `Teszt` + U+0000 + ` Elek`
- **THEN** the sign-in succeeds and `Teszt Elek` is stored

#### Scenario: Only spaces
- **GIVEN** a user named `Teszt Elek`
- **WHEN** they sign in with Apple and the request's name is three spaces
- **THEN** their name is unchanged

### Requirement: Sign-in and household changes do not undo each other
A sign-in SHALL NOT change the household of an existing user, and a change of the user's household SHALL NOT change their name or email address, even when both happen at the same time.

#### Scenario: Household change during a sign-in
- **GIVEN** a user in household A
- **WHEN** the user is moved to household B while a sign-in with a new name is running
- **THEN** afterwards the user is in household B and has the new name, whichever finished first

## REMOVED Requirements

### Requirement: No personal data beyond the provider identity is stored
**Reason**: The Profile screen shows the user's name and email address, and household members see each other's names.
**Migration**: Replaced by "Only the name and email address are stored as personal data". Existing users get both at their next sign-in.
