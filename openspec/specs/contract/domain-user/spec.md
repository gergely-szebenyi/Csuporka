# domain-user Specification

## Purpose

Defines who a Csuporka user is: how an account is identified, which household it belongs to, and what deleting the account removes.

## Requirements

### Requirement: Users are identified by sign-in provider
Every user SHALL have a UUID assigned by the backend. An account SHALL be identified by its sign-in provider together with the user ID that provider gives. Email SHALL NOT identify an account, and accounts SHALL NOT be linked by email.

#### Scenario: Same email with Google and Apple
- **WHEN** a person signs in with Google and later with Apple, and both providers report the same email
- **THEN** two separate accounts exist, each with its own UUID and its own household

#### Scenario: Returning user
- **WHEN** a user signs in again with the same provider and the same provider user ID
- **THEN** they get the account they had before

### Requirement: Every user belongs to exactly one household
Every user SHALL belong to exactly one household at all times. A user who has not created or joined a shared household SHALL belong to a personal household of their own.

#### Scenario: New user
- **WHEN** a person signs in for the first time
- **THEN** their account belongs to a new personal household with no other members

### Requirement: Account deletion is permanent
Deleting an account SHALL remove the user permanently; it SHALL NOT be possible to restore it. What happens to the household's data is defined in `specs/contract/domain-household/spec.md`, requirement "A household ends with its last member".

#### Scenario: Signing in after deletion
- **WHEN** a user deletes their account and later signs in with the same provider and provider user ID
- **THEN** a new account with a new UUID and a new personal household is created, and none of the old account's data is restored
