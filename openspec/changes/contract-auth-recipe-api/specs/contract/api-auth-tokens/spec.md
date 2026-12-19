# Spec Delta

## ADDED Requirements

### Requirement: Sign-in and refresh answer 200
A successful sign-in and a successful refresh SHALL return 200 with both tokens in the body. Starting a session SHALL NOT count as creating an item, so the 201 of `specs/contract/api-conventions/spec.md`, requirement "Success responses", SHALL NOT apply to them.

#### Scenario: First sign-in
- **WHEN** a person signs in for the first time and a new account and session are created
- **THEN** the response is 200 with an access token and a refresh token

#### Scenario: Refresh
- **WHEN** a refresh succeeds
- **THEN** the response is 200 with a new access token and a new refresh token

### Requirement: Sign-in is bound to a nonce
Every sign-in request SHALL carry a nonce that the app created for that sign-in, in its raw form. The app SHALL give the provider the nonce's hash: the SHA-256 of the nonce's UTF-8 bytes, written as 64 lowercase hexadecimal digits. The backend SHALL accept a Google or Apple token only when its nonce equals that hash of the sent nonce; otherwise it SHALL answer 401 `INVALID_PROVIDER_TOKEN` and start no session.

#### Scenario: Hash of a known nonce
- **WHEN** the raw nonce is `abc`
- **THEN** its hash is `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`

#### Scenario: Matching nonce
- **WHEN** a sign-in sends the raw nonce `abc` with a valid provider token whose nonce is `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`
- **THEN** the sign-in succeeds

#### Scenario: Token from another sign-in
- **WHEN** a sign-in sends a valid provider token together with a raw nonce whose hash is not the token's nonce
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN` and no session is created

#### Scenario: Nonce sent unhashed to the provider
- **WHEN** a sign-in sends the raw nonce `abc` with a valid provider token whose nonce is `abc`
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN` and no session is created

#### Scenario: Token without a nonce
- **WHEN** a sign-in sends a raw nonce with a valid provider token that carries no nonce
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN` and no session is created
