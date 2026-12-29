# backend-identity Specification

## Purpose

Defines what the backend's stored users and households guarantee, below any endpoint: how an account's identity is kept unique, how a user is tied to one household, which household names can be stored, and which personal data is kept.

## Requirements

### Requirement: One stored account per provider identity
The backend SHALL store at most one user for each combination of sign-in provider and provider user ID, as `specs/contract/domain-user/spec.md`, requirement "Users are identified by sign-in provider", defines. Storing a second user with the same provider and provider user ID SHALL fail and leave the first user unchanged.

#### Scenario: Same provider identity twice
- **GIVEN** a stored user with provider `GOOGLE` and provider user ID `1234`
- **WHEN** another user with provider `GOOGLE` and provider user ID `1234` is stored
- **THEN** storing fails and only the first user exists

#### Scenario: Same provider user ID at another provider
- **GIVEN** a stored user with provider `GOOGLE` and provider user ID `1234`
- **WHEN** a user with provider `APPLE` and provider user ID `1234` is stored
- **THEN** both users exist

#### Scenario: Finding a returning user
- **GIVEN** a stored user with provider `APPLE` and provider user ID `abc`
- **WHEN** the backend looks up provider `APPLE` and provider user ID `abc`
- **THEN** it finds that user with its UUID and household

### Requirement: Only Google and Apple identities are stored
A stored user's provider SHALL be one of the contract's sign-in providers, Google or Apple. Storing any other provider SHALL fail.

#### Scenario: Unknown provider
- **WHEN** a user row with the provider `FACEBOOK` is written to the database
- **THEN** the write fails

### Requirement: A stored user always has a household
Every stored user SHALL refer to exactly one existing household, as `specs/contract/domain-user/spec.md`, requirement "Every user belongs to exactly one household", defines. Storing a user without a household or with a household that does not exist SHALL fail, and a household SHALL NOT be deleted while a user still refers to it.

#### Scenario: User with a missing household
- **WHEN** a user is stored with a household UUID that no household has
- **THEN** storing fails

#### Scenario: Deleting a household that has a member
- **GIVEN** a stored user whose household is H
- **WHEN** household H is deleted
- **THEN** the deletion fails and H still exists

### Requirement: Stored household names follow the name rule
A stored household SHALL have either no name, which marks a personal household, or a name of 1 to 50 characters, as `specs/contract/domain-household/spec.md`, requirement "Only shared households have a name", defines. Storing an empty name or a name longer than 50 characters SHALL fail.

#### Scenario: Personal household
- **WHEN** a household without a name is stored and read back
- **THEN** it has no name

#### Scenario: Name at the limits
- **WHEN** households named `A` and with a name of 50 characters are stored
- **THEN** both are stored with their names unchanged

#### Scenario: Empty name
- **WHEN** a household with the name `""` is written to the database
- **THEN** the write fails

#### Scenario: Name over the limit
- **WHEN** a household with a name of 51 characters is written to the database
- **THEN** the write fails

### Requirement: Identities are assigned by the backend
The backend SHALL give every new user and every new household a random UUID and record when it was created, in UTC. A UUID SHALL NOT be reused for another user or household.

#### Scenario: New user and household
- **WHEN** a user and their household are stored
- **THEN** each has a UUID that no other user or household has, and a creation time taken from the backend's clock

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
