# backend-security Specification

## Purpose

Defines what only the backend decides about access tokens: how they are signed and what they carry, how the signing key is configured, and how a request with an unusable token, or a failure while checking it, is answered.

## Requirements

### Requirement: Access tokens are signed JWTs naming the user and session
An access token SHALL be a JWT signed with HMAC-SHA256 under the backend's signing key. It SHALL carry the user's UUID as `sub`, the session's UUID as `sid`, and its issue and expiry times as `iat` and `exp`, with `exp` 15 minutes after `iat`. It SHALL carry no household, email address or name.

#### Scenario: Claims of an issued token
- **WHEN** the backend issues an access token for a user and a session
- **THEN** its payload holds exactly `sub`, `sid`, `iat` and `exp`, and `exp` is `iat` plus 900 seconds

### Requirement: Only tokens signed with the backend's key and algorithm are accepted
The backend SHALL accept an access token only when it is signed with HMAC-SHA256 under its own key. A token that is unsigned (`alg: none`), signed with another algorithm, signed with another key, or not a readable JWT SHALL get 401 `UNAUTHENTICATED`.

#### Scenario: Unsigned token
- **WHEN** a request to a protected endpoint carries a token with `alg: none` and valid claims
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Token signed with another key
- **WHEN** a request to a protected endpoint carries an otherwise valid token signed with a different key
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Not a JWT
- **WHEN** a request to a protected endpoint carries `Authorization: Bearer abc`
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: A token needs readable user and session claims
The backend SHALL reject with 401 `UNAUTHENTICATED` a correctly signed, unexpired token whose `sub` or `sid` is missing or is not a UUID.

#### Scenario: Missing session claim
- **WHEN** a request carries a correctly signed, unexpired token without `sid`
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: The signing key comes from configuration and is checked at startup
The backend SHALL read its signing key, Base64-encoded, from the environment variable `ACCESS_TOKEN_KEY` outside the `local` profile, with no default. The `local` profile SHALL use a fixed development key. The backend SHALL fail to start when the key is missing, is not valid Base64, or is shorter than 32 bytes once decoded.

#### Scenario: Missing key on a server
- **GIVEN** the `prod` profile is set and `ACCESS_TOKEN_KEY` is not set
- **WHEN** the backend starts
- **THEN** it fails to start

#### Scenario: Key too short
- **GIVEN** `ACCESS_TOKEN_KEY` decodes to 16 bytes
- **WHEN** the backend starts
- **THEN** it fails to start

#### Scenario: Local start without the variable
- **GIVEN** the `local` profile is set and `ACCESS_TOKEN_KEY` is not set
- **WHEN** the backend starts
- **THEN** it starts with the development key

### Requirement: An unusable token gets the same 401 answer
Every request that needs a token and has none, or has one that is malformed, wrongly signed, expired, has unreadable claims or names a user who no longer exists, SHALL get 401 with the problem body `UNAUTHENTICATED` and the header `WWW-Authenticate: Bearer`, and the answer SHALL NOT say which of these applied. The backend SHALL NOT log these 401s.

#### Scenario: Expired and forged tokens look the same
- **WHEN** one request carries an expired token and another a token signed with another key
- **THEN** both responses have status 401, the header `WWW-Authenticate: Bearer` and the same problem body

#### Scenario: No log line for a 401
- **WHEN** a request without a token calls a protected endpoint
- **THEN** the backend writes no log line at `WARN` or `ERROR`

### Requirement: Public paths ignore the Authorization header
On sign-in, refresh and every path outside `/api`, the backend SHALL NOT read the `Authorization` header, so that a missing, malformed or expired token gives the same result as no token.

#### Scenario: Health check with a forged token
- **WHEN** a client calls `GET /actuator/health` with `Authorization: Bearer abc`
- **THEN** the answer is 200 with the body `{"status":"UP"}`

#### Scenario: Sign-in path with a forged token
- **WHEN** a client calls `POST /api/auth/sign-in` with `Authorization: Bearer abc`
- **THEN** the response is not 401

### Requirement: A failure while checking a token is an internal error
When checking an access token fails unexpectedly, for example because the database does not answer, the backend SHALL answer 500 `INTERNAL_ERROR` as defined in `specs/contract/api-errors/spec.md`, requirement "Internal errors reveal no details", and SHALL log the failure at `ERROR` with its stack trace and without the token.

#### Scenario: User lookup fails
- **WHEN** a request carries a valid token and looking up its user throws an unexpected error
- **THEN** the response is 500 `INTERNAL_ERROR` with content type `application/problem+json`, and the log has one `ERROR` entry that does not contain the token
