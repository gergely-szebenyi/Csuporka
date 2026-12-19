# api-auth-tokens Specification

## Purpose

Defines how the app proves who it is to the Csuporka API: where access and refresh tokens travel, how long they last, how sessions per device start and end, and how the app refreshes tokens.

## Requirements

### Requirement: Only sign-in and refresh are public
Under `/api`, sign-in and token refresh SHALL be the only endpoints that work without an access token. Every other endpoint under it, logout included, SHALL require a valid access token and SHALL return 401 `UNAUTHENTICATED` without one. Sign-in and refresh SHALL ignore the `Authorization` header: a missing, invalid or expired access token SHALL NOT change their result.

#### Scenario: Logout without a token
- **WHEN** a logout request carries no access token
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Refresh without an access token
- **WHEN** a refresh request carries a valid refresh token and no access token
- **THEN** the refresh succeeds

#### Scenario: Refresh with an expired access token
- **WHEN** a refresh request carries a valid refresh token and an access token that expired 5 minutes ago
- **THEN** the refresh succeeds

### Requirement: Access tokens travel in the Authorization header
The app SHALL send the access token in the `Authorization` header as `Bearer <token>`. The backend SHALL read the access token only from that header, and no token SHALL be sent or set as a cookie. The app SHALL send the access token and the refresh token only to the Csuporka backend's base URL for its build, and SHALL NOT send either to another host, including when it follows a redirect.

#### Scenario: Token in the header
- **WHEN** the app loads the recipe collection with a valid access token in the `Authorization` header
- **THEN** the backend returns the collection

#### Scenario: Token in the query string
- **WHEN** a request carries a valid access token only as a query parameter
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Request to another host
- **WHEN** the app sends a request to a host other than the backend
- **THEN** the request carries no `Authorization` header

### Requirement: Access tokens last 15 minutes
An access token SHALL be accepted until 15 minutes after it was issued and SHALL get 401 `UNAUTHENTICATED` from then on, with no clock tolerance; the backend issues and checks its own tokens.

#### Scenario: Token after 14 minutes
- **WHEN** a request carries an access token issued 14 minutes earlier
- **THEN** it is accepted

#### Scenario: Token after 15 minutes and 1 second
- **WHEN** a request carries an access token issued 15 minutes and 1 second earlier
- **THEN** the response is 401 `UNAUTHENTICATED`

### Requirement: Refresh tokens travel in the body
A successful sign-in and a successful refresh SHALL return an access token and a refresh token in the response body. A refresh request SHALL carry the refresh token in its body.

#### Scenario: Sign-in response
- **WHEN** a user signs in successfully
- **THEN** the response body contains an access token and a refresh token

### Requirement: Logs hold no tokens or personal data
Neither the backend nor the app SHALL write an access token, a refresh token or a provider token to a log, a crash report, an analytics event or any other telemetry, in any build or environment, including what libraries write, such as HTTP client logging, request logging and SQL parameter logging. Logs SHALL NOT contain a user's email address, a user's name or a household's name; a user MAY be identified in a log by their UUID.

#### Scenario: Request logging in a debug build
- **WHEN** a debug build of the app logs a refresh request and its response
- **THEN** the log contains neither refresh token nor access token

#### Scenario: Ordinary request in a debug build
- **WHEN** a debug build of the app logs a request that carries an access token
- **THEN** the log does not contain the access token

#### Scenario: Sign-in logged by the backend
- **WHEN** the backend logs a sign-in
- **THEN** the log contains no email address, name or token

#### Scenario: Crash during a refresh
- **WHEN** the app reports a crash or error while a refresh is running
- **THEN** the report contains neither refresh token nor access token

### Requirement: Refresh rotates the refresh token
Each successful refresh SHALL return a new access token and a new refresh token, and the refresh token it used SHALL stop working. The new refresh token SHALL be valid for 30 days from that refresh. A refresh token not used within 30 days SHALL expire and get 401 `INVALID_REFRESH_TOKEN`.

#### Scenario: Refresh on day 29 and again on day 58
- **WHEN** a refresh token issued 29 days ago is used to refresh, and the refresh token it returns is used 29 days after that
- **THEN** both refreshes succeed

#### Scenario: Refresh after 31 days
- **WHEN** a refresh token issued 31 days ago, and never used, is sent to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

### Requirement: A refresh token works only once
A refresh token SHALL be accepted at most once, even when several refresh requests carry it at the same time. Every other request with that token SHALL be treated as reuse, as defined in requirement "Reusing a rotated refresh token ends its session".

#### Scenario: Two refreshes with the same token at once
- **WHEN** ten refresh requests carrying the same refresh token are sent at once
- **THEN** at most one returns new tokens, every other gets 401 `INVALID_REFRESH_TOKEN`, and afterwards every refresh token of that session gets 401 `INVALID_REFRESH_TOKEN`

### Requirement: Each device has its own session
Each sign-in SHALL start a new session with its own refresh token. A user MAY have several sessions at once, one per signed-in device, and a refresh or logout in one session SHALL NOT affect the others.

#### Scenario: Phone and tablet
- **WHEN** a user is signed in on a phone and a tablet and the phone refreshes its tokens
- **THEN** the tablet's refresh token still works

### Requirement: Logout ends the current session
Logout SHALL end only the session of the device that sends it and SHALL return 204. That session's refresh token SHALL stop working at once. Its access token SHALL keep working until it expires. A logout whose session has already ended SHALL return 204 and change nothing. When the user of the access token no longer exists, logout SHALL return 401 `UNAUTHENTICATED`, as defined in requirement "Account deletion ends every session".

#### Scenario: Refresh after logout
- **WHEN** a device logs out and then sends its old refresh token to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

#### Scenario: Other device after logout
- **WHEN** a user logs out on the phone
- **THEN** the tablet's refresh token still works

#### Scenario: Repeated logout
- **WHEN** a device sends logout twice with the same access token
- **THEN** both responses are 204

#### Scenario: Access token after logout
- **WHEN** a device logs out and sends a request with its unexpired access token
- **THEN** the request succeeds

#### Scenario: Logout while a refresh is running
- **WHEN** a refresh and a logout for the same session arrive at the same time
- **THEN** after both have finished, no refresh token of that session works

### Requirement: The app signs out at once on logout
The app SHALL discard both tokens and show the sign-in screen when the user logs out, whether or not the logout request gets a response, and a refresh that finishes after that SHALL NOT store its tokens.

#### Scenario: Logout without a network
- **WHEN** the user logs out and the logout request gets no response
- **THEN** the app has no tokens and shows the sign-in screen

#### Scenario: Refresh finishing after logout
- **WHEN** the user logs out while a refresh is running, and the refresh then succeeds
- **THEN** the app stores no tokens and still shows the sign-in screen

### Requirement: Access tokens name their session
Every access token SHALL name the session it was issued for, and a refresh SHALL keep the same session. The backend SHALL identify the session that logout ends from the access token alone; a logout request carries no refresh token.

#### Scenario: Logout after refreshes
- **WHEN** a device has refreshed its tokens twice and then logs out with its latest access token
- **THEN** that device's session ends, and its latest refresh token gets 401 `INVALID_REFRESH_TOKEN`

### Requirement: Requests act on the user's current household
Every request SHALL act on the household the user belongs to when the backend handles the request, not on a household named in the access token. After a user joins another household, every later request SHALL act on the new household, including one sent with an access token issued before the join.

#### Scenario: Request right after joining
- **WHEN** a user joins another household and, within 15 minutes, creates a recipe with the access token issued before the join
- **THEN** the recipe belongs to the household they joined

### Requirement: Account deletion ends every session
When a user deletes their account, as defined in `specs/contract/domain-user/spec.md`, requirement "Account deletion is permanent", every session of the user SHALL end. Every refresh token of the user SHALL stop working, and every access token of the user SHALL get 401 `UNAUTHENTICATED` at once, before it expires.

#### Scenario: Access token after account deletion
- **WHEN** a user deletes their account on the phone and the tablet then sends a request with its unexpired access token
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Refresh token after account deletion
- **WHEN** a user deletes their account on the phone and the tablet then sends its refresh token to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

### Requirement: Reusing a rotated refresh token ends its session
When a refresh token that was already rotated is sent again, the backend SHALL reject it with 401 `INVALID_REFRESH_TOKEN` and SHALL end the session it belongs to, so that session's current refresh token stops working too. The user's other sessions SHALL stay. The backend SHALL recognize a rotated refresh token as reused for as long as its session lasts.

#### Scenario: Old token reused
- **WHEN** refresh token A was rotated to refresh token B and A is sent to refresh again
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN`, and refreshing with B also gets 401 `INVALID_REFRESH_TOKEN`

#### Scenario: Other sessions after reuse
- **WHEN** a session is ended because one of its rotated refresh tokens was reused
- **THEN** the refresh token of the user's other session still works

#### Scenario: Reuse long after rotation
- **WHEN** refresh token A was rotated to B 20 days ago, B was rotated since, and A is sent to refresh
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN` and the session's current refresh token stops working

### Requirement: The app runs one refresh at a time
The app SHALL run at most one token refresh at a time. A request that needs a refresh while one is running SHALL wait for its result and use the new access token. A request that gets 401 `UNAUTHENTICATED` for an access token older than the one now stored SHALL be repeated once with the stored access token, without a new refresh. A refresh SHALL always send the refresh token stored at the moment the refresh starts.

#### Scenario: Two requests get 401
- **WHEN** a second request gets 401 `UNAUTHENTICATED` while the refresh started for the first is still running
- **THEN** the app sends one refresh request, and both requests are repeated with the new access token

#### Scenario: 401 after the refresh has finished
- **WHEN** a request sent with the old access token gets 401 `UNAUTHENTICATED` after a refresh has finished
- **THEN** the app repeats it with the new access token and sends no second refresh

### Requirement: The app refreshes once after a 401
When a request gets 401 `UNAUTHENTICATED`, the app SHALL refresh the tokens and repeat the request once, and SHALL NOT refresh or repeat it again. A 401 with any other code, or whose body is not a readable problem, SHALL NOT start a refresh. The app SHALL store the new tokens before it repeats the original request. When the refresh gets `INVALID_REFRESH_TOKEN`, the app SHALL discard both tokens and take the user to the sign-in screen.

#### Scenario: Expired access token
- **WHEN** a request gets 401 `UNAUTHENTICATED` and the refresh succeeds
- **THEN** the app repeats the request once with the new access token

#### Scenario: Session ended
- **WHEN** a request gets 401 `UNAUTHENTICATED` and the refresh gets `INVALID_REFRESH_TOKEN`
- **THEN** the app discards both tokens and shows the sign-in screen

#### Scenario: Repeat gets 401 again
- **WHEN** a request gets 401 `UNAUTHENTICATED`, the refresh succeeds and the repeated request gets 401 `UNAUTHENTICATED` again
- **THEN** the app sends no further refresh and does not repeat the request again

#### Scenario: Rejected sign-in
- **WHEN** a sign-in request gets 401 `INVALID_PROVIDER_TOKEN`
- **THEN** the app sends no refresh request

### Requirement: A failed refresh keeps the tokens
When a refresh fails other than with `INVALID_REFRESH_TOKEN`, such as with no response, a timeout or a 5xx, the app SHALL keep the stored tokens, SHALL NOT repeat the refresh or the original request on its own, SHALL NOT show the sign-in screen, and SHALL report the original request as failed.

#### Scenario: Refresh response lost
- **WHEN** a request gets 401 `UNAUTHENTICATED` and the refresh gets no response
- **THEN** the app keeps both tokens, does not resend the refresh on its own, and reports the request as failed

#### Scenario: Next refresh after a lost rotation
- **WHEN** the backend rotated refresh token A but its response was lost, and the app later refreshes with A
- **THEN** the response is 401 `INVALID_REFRESH_TOKEN` and the session ends as defined in requirement "Reusing a rotated refresh token ends its session"; the app then behaves as in scenario "Session ended"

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
