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

### Requirement: No personal data beyond the provider identity is stored
The stored user SHALL consist of its UUID, provider, provider user ID, household and creation time only. The backend SHALL NOT store a user's email address or name.

#### Scenario: Stored user columns
- **WHEN** the users table is inspected
- **THEN** it has no column for an email address or a name
