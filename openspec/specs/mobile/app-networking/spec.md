# app-networking Specification

## Purpose

Defines how the app talks to the Csuporka backend: which backend a build uses, how long it waits for an answer, and which kind of failure it reports when a request does not succeed.

## Requirements

### Requirement: A build talks to its environment's backend
The app SHALL send every API request to the backend of the environment its build belongs to, as defined in `specs/mobile/mobile-build`, requirement "A build belongs to one environment". Staging and production builds SHALL use HTTPS.

#### Scenario: Local build on the Android emulator
- **WHEN** a `local` build runs on the Android emulator and sends a request
- **THEN** the request reaches the backend on port 8080 of the developer's computer

#### Scenario: Local build on the iOS simulator
- **WHEN** a `local` build runs on the iOS simulator and sends a request
- **THEN** the request reaches the backend on port 8080 of the developer's computer

#### Scenario: Staging build
- **WHEN** a `staging` build sends a request
- **THEN** the request goes to the staging address over HTTPS

### Requirement: The local backend's host can be set per build
A developer SHALL be able to name the host of the local backend when building the app, with the Gradle property `csuporka.localHost` or the Xcode setting `CSUPORKA_LOCAL_HOST`. Without a value, the host SHALL be the developer's computer as the emulator or simulator sees it. The value SHALL have no effect on staging and production builds.

#### Scenario: Build for a phone
- **WHEN** the app is built with `-Pcsuporka.localHost=my-mac.local`
- **THEN** its requests go to `http://my-mac.local:8080`

#### Scenario: Staging build with a local host
- **WHEN** the app is built for `staging` with `-Pcsuporka.localHost=my-mac.local`
- **THEN** its requests go to the staging address

### Requirement: Unencrypted connections are only local
The app SHALL NOT open an unencrypted HTTP connection to any host other than the developer's computer or a host on the local network. A release build of the Android app SHALL open none at all.

#### Scenario: Plain HTTP to a public host
- **WHEN** the app tries to call `http://example.com`
- **THEN** the platform blocks the connection

### Requirement: Requests time out
The app SHALL give up a request 30 seconds after it was sent, and SHALL then report a timeout. On Android it SHALL also give up when no connection is made within 10 seconds.

#### Scenario: Backend does not answer
- **WHEN** the backend accepts a request and sends no answer for 30 seconds
- **THEN** the request fails with a timeout

### Requirement: Redirects are not followed
The app SHALL NOT follow a redirect. It SHALL report the request as failed with an unexpected error.

#### Scenario: Redirect to another host
- **WHEN** a request gets a 302 that points to another host
- **THEN** the app sends no request to that host, and the request fails with an unexpected error

### Requirement: The error code decides the failure
When an error response is a readable problem, the app SHALL choose the failure it reports from the error code alone, and SHALL keep every field error of `VALIDATION_FAILED` with its path, code and limits, in the order received. The codes are defined in `specs/contract/api-errors`.

#### Scenario: Two conflicts
- **WHEN** one request gets 409 `DAY_ALREADY_PLANNED` and another 409 `LIMIT_REACHED`
- **THEN** the app reports two different failures

#### Scenario: Validation error
- **WHEN** a request gets 400 `VALIDATION_FAILED` with the field errors `name` `TOO_LONG` (maximum 100) and `ingredients[2].name` `REQUIRED`
- **THEN** the failure holds both field errors in this order, with the maximum 100 on the first

#### Scenario: Problem sent with another content type
- **WHEN** a request gets 404 with a `NOT_FOUND` problem sent as `text/plain`
- **THEN** the app reports that the item was not found

### Requirement: Unreadable responses are failures
The app SHALL report an error response that is not a readable problem as a server error when its status is 5xx, and as an unexpected error otherwise. A success response whose body cannot be read SHALL be an unexpected error. An error code the app does not know SHALL make a problem unreadable.

#### Scenario: HTML page from the proxy
- **WHEN** a request gets 502 with an HTML body
- **THEN** the app reports a server error

#### Scenario: 401 without a problem
- **WHEN** a request gets 401 with an empty body
- **THEN** the app reports an unexpected error, not an ended session

#### Scenario: Unknown error code
- **WHEN** a request gets 409 with the code `TEAPOT`
- **THEN** the app reports an unexpected error

#### Scenario: Success with a missing field
- **WHEN** a request gets 200 with a recipe that has no name field
- **THEN** the app reports an unexpected error

### Requirement: Network failures are told apart from timeouts
When a request gets no response, the app SHALL report either a timeout or a missing connection. A missing connection SHALL cover having no network, a host that cannot be found or reached, a connection that drops, and a secure connection that cannot be set up.

#### Scenario: Airplane mode
- **WHEN** a request is sent while the device has no network
- **THEN** the app reports a missing connection

#### Scenario: Backend not running
- **WHEN** a `local` build sends a request and no backend is running
- **THEN** the app reports a missing connection

### Requirement: A cancelled request is not a failure
When the app cancels a request, such as when the user leaves the screen, it SHALL report neither a success nor a failure for it.

#### Scenario: Screen closed while loading
- **WHEN** the user leaves a screen while its request is running
- **THEN** the request ends and no error is reported
