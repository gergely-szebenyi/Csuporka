# backend-auth Specification

## Purpose

Defines what only the backend decides about signing in: which Google and Apple tokens it accepts, how an account is created at the first sign-in, and what it keeps about sessions and refresh tokens.

## Requirements

### Requirement: Only the provider's own tokens are accepted
The backend SHALL accept an ID token only when it is signed with RS256 by a key the named provider currently publishes, and its issuer is that provider: `https://accounts.google.com` or `accounts.google.com` for Google, `https://appleid.apple.com` for Apple. Any other token SHALL get 401 `INVALID_PROVIDER_TOKEN`.

#### Scenario: Token signed with another key
- **WHEN** a sign-in sends an otherwise valid Google token signed with a key Google does not publish
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

#### Scenario: Token of the other provider
- **WHEN** a sign-in names the provider `APPLE` and sends a valid Google token
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

#### Scenario: Unsigned token
- **WHEN** a sign-in sends a token with `alg: none` and valid claims
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

#### Scenario: Not a token
- **WHEN** a sign-in sends the ID token `abc`
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

### Requirement: Provider tokens must be issued for Csuporka
The backend SHALL accept an ID token only when its audience contains one of the client IDs configured for the named provider, and it names a user in a non-empty `sub`. Otherwise it SHALL answer 401 `INVALID_PROVIDER_TOKEN`.

#### Scenario: Token for another app
- **WHEN** a sign-in sends a token that Google issued for another app's client ID
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

#### Scenario: Second configured client ID
- **GIVEN** two Google client IDs are configured
- **WHEN** a sign-in sends a valid token issued for the second one
- **THEN** the sign-in succeeds

### Requirement: Expired provider tokens are rejected
The backend SHALL reject an ID token with 401 `INVALID_PROVIDER_TOKEN` when more than 60 seconds have passed since its expiry, or when it has no expiry.

#### Scenario: Just expired
- **WHEN** a sign-in sends a token that expired 30 seconds ago
- **THEN** the sign-in succeeds

#### Scenario: Expired
- **WHEN** a sign-in sends a token that expired 2 minutes ago
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

#### Scenario: No expiry
- **WHEN** a sign-in sends an otherwise valid token without an expiry
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN`

### Requirement: Unavailable provider keys are an internal error
When the backend cannot get the provider's keys and so cannot check a token, it SHALL answer 500 `INTERNAL_ERROR`, start no session, and log the failure at `ERROR` without the token.

#### Scenario: Provider does not answer
- **GIVEN** the backend holds no keys of Google and Google's key address does not answer
- **WHEN** a sign-in sends a Google token
- **THEN** the response is 500 `INTERNAL_ERROR` and no user or session is created

### Requirement: Client IDs come from configuration and are checked at startup
The backend SHALL read the accepted client IDs from the environment variables `GOOGLE_CLIENT_IDS` and `APPLE_CLIENT_IDS`, each a comma-separated list, outside the `local` profile, with no default. It SHALL fail to start when either is missing or holds no client ID.

#### Scenario: Missing client IDs on a server
- **GIVEN** the `prod` profile is set and `APPLE_CLIENT_IDS` is not set
- **WHEN** the backend starts
- **THEN** it fails to start

#### Scenario: Empty list
- **GIVEN** `GOOGLE_CLIENT_IDS` is empty
- **WHEN** the backend starts
- **THEN** it fails to start

### Requirement: The first sign-in creates one complete account
The first sign-in of a provider identity SHALL create the user, their personal household and the session together, or none of them. Several first sign-ins of the same identity at once SHALL create one user and one household, and each of them SHALL succeed with its own session.

#### Scenario: First sign-in
- **WHEN** a person signs in for the first time
- **THEN** one user, one household without a name and one session exist for them

#### Scenario: Returning user
- **WHEN** a user who has signed in before signs in again
- **THEN** no user or household is created, and they have one more session

#### Scenario: Two first sign-ins at once
- **WHEN** two valid first sign-ins of the same provider identity run at the same time
- **THEN** both get tokens for the same user, and one user and one household exist

### Requirement: Refresh tokens are random and stored only as a hash
A refresh token SHALL be made of 32 bytes from a cryptographically secure random generator. The backend SHALL store only its SHA-256 hash, never the token itself.

#### Scenario: Stored token
- **WHEN** a user signs in and the refresh tokens table is inspected
- **THEN** it holds the SHA-256 of the returned refresh token, and the returned token appears in no column

### Requirement: Nothing is kept of an ended session
When a session ends by logout, by reuse of a rotated refresh token or by deletion of its user, the backend SHALL delete the session and all its refresh tokens.

#### Scenario: Logout
- **WHEN** a device that has refreshed twice logs out
- **THEN** no row of its session or of its three refresh tokens remains

#### Scenario: Reuse
- **WHEN** a rotated refresh token is reused and gets 401 `INVALID_REFRESH_TOKEN`
- **THEN** no row of its session or refresh tokens remains

#### Scenario: Deleted user
- **WHEN** a user with two sessions is deleted from the database
- **THEN** no row of either session or of their refresh tokens remains

### Requirement: Expired sessions are deleted daily
Once a day the backend SHALL delete every session whose current refresh token has expired, with all its refresh tokens. Other sessions SHALL stay.

#### Scenario: Daily cleanup
- **GIVEN** one session last refreshed 31 days ago and one last refreshed 29 days ago
- **WHEN** the cleanup runs
- **THEN** only the second session remains, and its refresh token still works
