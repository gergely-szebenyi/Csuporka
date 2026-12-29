# Spec Delta

## MODIFIED Requirements

### Requirement: Sign-in and refresh requests are checked only for empty values
The sign-in validator SHALL return a `REQUIRED` field error for an ID token or nonce that is empty or holds only whitespace, and the refresh validator for such a refresh token. Neither SHALL limit the length of a token or a nonce, and the sign-in validator SHALL NOT check the name; a token that is not empty but wrong SHALL be left to verification, which answers with 401 as `specs/contract/api-errors/spec.md` defines.

#### Scenario: Refresh token of only spaces
- **WHEN** a refresh request with a refresh token of three spaces is checked
- **THEN** the validator returns one field error for the refresh token with the code `REQUIRED`, so the backend answers 400 `VALIDATION_FAILED`, not 401

#### Scenario: Empty ID token and nonce
- **WHEN** a sign-in request with an empty ID token and an empty nonce is checked
- **THEN** the validator returns a `REQUIRED` field error for the ID token and then one for the nonce

#### Scenario: Very long ID token
- **WHEN** a sign-in request with an ID token of 10000 characters and a nonce is checked
- **THEN** the validator returns no field error

#### Scenario: Any name
- **WHEN** sign-in requests with an ID token, a nonce and the name `null`, `""` or a text of 1000 characters are checked
- **THEN** the validator returns no field error for any of them
