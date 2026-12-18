# Spec Delta

## Purpose

Defines how the app proves who it is to the Csuporka API: where access and refresh tokens travel, how long they last, how sessions per device start and end, how the app refreshes tokens, and what a rate-limited request gets.

## ADDED Requirements

### Requirement: Only sign-in and refresh are public
Sign-in and token refresh SHALL be the only endpoints that work without an access token. Every other endpoint, logout included, SHALL require a valid access token and SHALL return 401 `UNAUTHENTICATED` without one.

#### Scenario: Logout without a token
- **WHEN** a logout request carries no access token
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Refresh without an access token
- **WHEN** a refresh request carries a valid refresh token and no access token
- **THEN** the refresh succeeds

### Requirement: Access tokens travel in the Authorization header
The app SHALL send the access token in the `Authorization` header as `Bearer <token>`. The backend SHALL read the access token only from that header, and no token SHALL be sent or set as a cookie.

#### Scenario: Token in the header
- **WHEN** the app loads the recipe collection with a valid access token in the `Authorization` header
- **THEN** the backend returns the collection

#### Scenario: Token in the query string
- **WHEN** a request carries a valid access token only as a query parameter
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: Access tokens last 15 minutes
An access token SHALL expire 15 minutes after it was issued. A request with an expired access token SHALL get 401 `UNAUTHENTICATED`.

#### Scenario: Token after 16 minutes
- **WHEN** a request carries an access token issued 16 minutes earlier
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: Refresh tokens travel in the body
A successful sign-in and a successful refresh SHALL return an access token and a refresh token in the response body. A refresh request SHALL carry the refresh token in its body.

#### Scenario: Sign-in response
- **WHEN** a user signs in successfully
- **THEN** the response body contains an access token and a refresh token

### Requirement: Refresh rotates the refresh token
Each successful refresh SHALL return a new access token and a new refresh token, and the refresh token it used SHALL stop working. The new refresh token SHALL be valid for 30 days from that refresh. A refresh token not used within 30 days SHALL expire and get 401 `INVALID_REFRESH_TOKEN`.

#### Scenario: Refresh on day 29
- **WHEN** a refresh token issued 29 days ago is used
- **THEN** the refresh succeeds and the new refresh token is valid for another 30 days

#### Scenario: Refresh after 31 days
- **WHEN** a refresh token issued 31 days ago, and never used, is sent to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

### Requirement: Each device has its own session
Each sign-in SHALL start a new session with its own refresh token. A user MAY have several sessions at once, one per signed-in device, and a refresh or logout in one session SHALL NOT affect the others.

#### Scenario: Phone and tablet
- **WHEN** a user is signed in on a phone and a tablet and the phone refreshes its tokens
- **THEN** the tablet's refresh token still works

### Requirement: Logout ends the current session
Logout SHALL end only the session of the device that sends it and SHALL return 204. That session's refresh token SHALL stop working at once. Its access token SHALL keep working until it expires; the app SHALL discard both tokens. A logout whose session has already ended SHALL return 204 and change nothing.

#### Scenario: Refresh after logout
- **WHEN** a device logs out and then sends its old refresh token to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

#### Scenario: Other device after logout
- **WHEN** a user logs out on the phone
- **THEN** the tablet stays signed in

#### Scenario: Repeated logout
- **WHEN** a device sends logout twice with the same access token
- **THEN** both responses are 204

### Requirement: Account deletion ends every session
When a user deletes their account, as defined in `specs/contract/domain-user/spec.md`, requirement "Account deletion is permanent", every session of the user SHALL end. Every refresh token of the user SHALL stop working, and every access token of the user SHALL get 401 `UNAUTHENTICATED` at once, before it expires.

#### Scenario: Access token after account deletion
- **WHEN** a user deletes their account on the phone and the tablet then sends a request with its unexpired access token
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: Reusing a rotated refresh token ends its session
When a refresh token that was already rotated is sent again, the backend SHALL reject it with 401 `INVALID_REFRESH_TOKEN` and SHALL end the session it belongs to, so that session's current refresh token stops working too. The user's other sessions SHALL stay.

#### Scenario: Old token reused
- **WHEN** refresh token A was rotated to refresh token B and A is sent to refresh again
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`, B stops working, and the user's sessions on other devices still work

### Requirement: The app runs one refresh at a time
The app SHALL run at most one token refresh at a time. A request that needs a refresh while one is running SHALL wait for its result and use the new access token.

#### Scenario: Two requests get 401
- **WHEN** two requests of the app get 401 `UNAUTHENTICATED` at the same time
- **THEN** the app sends one refresh request, and both requests are repeated with the new access token

### Requirement: The app refreshes once after a 401
When a request gets 401 `UNAUTHENTICATED`, the app SHALL refresh the tokens and repeat the request once, and SHALL NOT refresh or repeat it again. When the refresh gets `INVALID_REFRESH_TOKEN`, the app SHALL discard both tokens and take the user to the sign-in screen.

#### Scenario: Expired access token
- **WHEN** a request gets 401 `UNAUTHENTICATED` and the refresh succeeds
- **THEN** the app repeats the request once with the new access token

#### Scenario: Session ended
- **WHEN** a request gets 401 `UNAUTHENTICATED` and the refresh gets `INVALID_REFRESH_TOKEN`
- **THEN** the app discards both tokens and shows the sign-in screen

### Requirement: Rate-limited requests
A request the backend rejects for exceeding a rate limit SHALL get 429 `RATE_LIMITED` with a `Retry-After` header giving the wait in whole seconds. The app SHALL NOT repeat the request on its own and SHALL tell the user to try again later. Which endpoints are limited, and how, is defined by the backend's auth feature.

#### Scenario: Too many sign-in attempts
- **WHEN** a sign-in request exceeds the rate limit
- **THEN** the response is 429 `RATE_LIMITED` with a `Retry-After` header, and the app does not send it again on its own
