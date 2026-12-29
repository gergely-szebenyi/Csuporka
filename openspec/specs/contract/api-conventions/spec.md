# api-conventions Specification

## Purpose

Defines how every Csuporka API endpoint behaves on the wire: the base path, formats of dates, UUIDs and empty values, how unknown data is treated, and what successful requests return.

## Requirements

### Requirement: Endpoints share a base path
Every API endpoint SHALL live under `/api`. The API SHALL have no version: a change MAY alter or remove an existing endpoint or field, and the backend and the app SHALL be changed together.

#### Scenario: Endpoint path
- **WHEN** the app calls any endpoint of the API
- **THEN** the path starts with `/api/`

### Requirement: Endpoints outside the API
The conventions in this spec, in `specs/contract/api-errors/spec.md` and in `specs/contract/api-auth-tokens/spec.md` SHALL cover the JSON API under `/api`. Endpoints outside it, such as the health check, the OpenAPI schema and a sign-in provider's callback, are not part of the API; the chunk that adds one SHALL define whether it needs a token and what it accepts and returns.

#### Scenario: Health check without a token
- **WHEN** the deploy script calls the backend's health check without an access token
- **THEN** the answer is the one the chunk that added the health check defines, not 401 `UNAUTHENTICATED`

### Requirement: Field names follow the contract
Every JSON field name SHALL be the name of the matching property in the Kotlin contract types, written in camelCase. Neither side SHALL rename a field on the wire.

#### Scenario: Property name on the wire
- **WHEN** a contract type has the property `createdAt`
- **THEN** the JSON field is `createdAt`

### Requirement: Fixed-list keys are the same on both sides
A value of a fixed list, such as a category or a unit, SHALL be sent as exactly the key its domain spec names, such as `VEGETABLE_STEW` or `DECAGRAM`, compared case-sensitively. The backend's JSON settings SHALL write and read the same field names and keys as the contract's serializer, whatever annotations the contract types carry.

#### Scenario: Unit key on the wire
- **WHEN** a recipe with an ingredient line in dkg is returned
- **THEN** the unit is sent as `DECAGRAM`

#### Scenario: Key in another letter case
- **WHEN** a recipe is saved with the unit `decagram`
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST`

### Requirement: Timestamps are UTC with milliseconds
Every timestamp SHALL be sent as an ISO 8601 string in UTC with exactly three digits of milliseconds and a `Z` suffix. A more precise time SHALL be cut to milliseconds, not rounded, and a later read SHALL return the same value as the response that created it.

#### Scenario: Timestamp format
- **WHEN** a recipe was created at 10:15:30.123 Budapest time on 18 December 2026
- **THEN** its created time is sent as `2026-12-18T09:15:30.123Z`

#### Scenario: Whole second
- **WHEN** a timestamp falls exactly on a whole second
- **THEN** it is still sent with three digits of milliseconds, such as `2026-12-18T09:15:30.000Z`

### Requirement: Calendar days and times of day are in Budapest time
A calendar day, such as a plan entry's date, SHALL be an ISO 8601 date without a time of day (`YYYY-MM-DD`) and SHALL mean that day in the Europe/Budapest time zone. A time of day SHALL be `HH:mm` on a 24-hour clock and SHALL mean that time in Budapest. Neither SHALL carry an offset or a time zone.

#### Scenario: Plan entry date
- **WHEN** a recipe is planned for 18 December 2026
- **THEN** the date is sent as `2026-12-18`

#### Scenario: Time of day
- **WHEN** a time of day of ten in the morning is sent
- **THEN** it is sent as `10:00`

### Requirement: The backend's clock decides today
The backend's clock SHALL decide which day is today. When the app's own date differs, the backend's answer SHALL stand, and the app SHALL reload the plan after an `OUT_OF_RANGE` or `PAST_DAY_READ_ONLY` rejection. The app SHALL take today from the backend, which SHALL send it with the plan it returns; the app SHALL NOT work out today from the device clock.

#### Scenario: Screen left open past midnight
- **WHEN** the plan screen was loaded at 23:59 and a recipe is planned at 00:01 for the day that has just become yesterday
- **THEN** the backend rejects it with 400 `VALIDATION_FAILED` and an `OUT_OF_RANGE` field error for the date

#### Scenario: App reloads after a date out of range
- **WHEN** the app's request to plan a recipe gets 400 `VALIDATION_FAILED` with an `OUT_OF_RANGE` field error for the date
- **THEN** the app requests the plan again

#### Scenario: App reloads after a past-day rejection
- **WHEN** the app's delete of a plan entry gets 409 `PAST_DAY_READ_ONLY`
- **THEN** the app requests the plan again

#### Scenario: Device clock a day ahead
- **WHEN** the device clock is one day ahead and the plan is loaded
- **THEN** the app shows the window that starts on the backend's today

### Requirement: Times of day across daylight saving changes
A feature that acts at a time of day SHALL define what happens on days when that time does not exist or occurs twice in Budapest because of a daylight saving change.

#### Scenario: Feature with a time of day
- **WHEN** a change adds a feature that acts at a time of day, such as a reminder
- **THEN** its spec has one scenario for a time skipped by the spring change and one for a time repeated by the autumn change; this is checked when that spec is reviewed

### Requirement: Documented fields are always present
Every field a contract type documents SHALL be present in every request and response. An empty text SHALL be sent as `""` and an empty list as `[]`. `null` SHALL be sent only in a field that a spec documents as nullable, and SHALL mean that the value does not exist.

#### Scenario: Recipe without a description
- **WHEN** a recipe without a description is returned
- **THEN** its description field is present with the value `""`

#### Scenario: Personal household
- **WHEN** a personal household is returned
- **THEN** its name field is present with the value `null`, as documented in `specs/contract/domain-household/spec.md`, requirement "Only shared households have a name"

#### Scenario: Request with empty values
- **WHEN** the app sends a recipe with an empty description, no ingredient lines and no categories
- **THEN** the request body has the description field with the value `""` and the ingredient and category fields with the value `[]`

### Requirement: Unknown fields are ignored
The backend SHALL ignore request fields it does not know, and the app SHALL ignore response fields it does not know. Neither SHALL reject a message because of an unknown field.

#### Scenario: Unknown request field
- **WHEN** the backend receives a valid recipe with an extra field `color`
- **THEN** the recipe is accepted and `color` is not stored

#### Scenario: Unknown response field
- **WHEN** the app receives a response with a field it does not know
- **THEN** the app reads the rest of the response as usual

### Requirement: UUIDs are lowercase and case-insensitive
The backend SHALL send every UUID in lowercase canonical form (8-4-4-4-12 hexadecimal digits with hyphens). It SHALL accept a UUID in any letter case and treat it as the same UUID.

#### Scenario: UUID in a response
- **WHEN** the backend returns a recipe
- **THEN** its UUID is in lowercase canonical form

#### Scenario: Uppercase UUID in a request
- **WHEN** the app requests a recipe by its UUID written in uppercase
- **THEN** the backend returns that recipe

### Requirement: Text length is counted the same on both sides
A text's length SHALL be its number of UTF-16 code units (Kotlin `String.length`) as sent, without normalization. Every character limit in the specs and every minimum and maximum of a field error SHALL use this count. Whitespace SHALL mean a character for which Kotlin `Char.isWhitespace()` is true, and both sides SHALL decide that a text is empty with Kotlin `String.isBlank()`. A text SHALL be stored and returned as sent, without trimming.

#### Scenario: Name with an emoji
- **WHEN** the backend receives a recipe name of 99 letters and one emoji, which takes two UTF-16 code units
- **THEN** it rejects it with `TOO_LONG` and the maximum 100

#### Scenario: Name with an emoji in the app
- **WHEN** a user enters a recipe name of 99 letters and one emoji
- **THEN** the app's validator counts 101 characters and does not let it be sent

### Requirement: Updates replace the whole item
An update SHALL send every field of the item that the client may set, and those fields SHALL be replaced as a whole with the values sent. The item SHALL be identified only by the request path. Its UUID, household, and created and updated times SHALL NOT be taken from the request body. A feature MAY define a separate endpoint that changes a single field, such as the checked state of a shopping list item.

#### Scenario: Update with an emptied description
- **WHEN** a recipe is updated with the description `""`
- **THEN** a later read returns the description `""`

#### Scenario: Update with fewer ingredient lines
- **WHEN** a recipe with three ingredient lines is updated with only the first two
- **THEN** a later read returns exactly those two lines

#### Scenario: Body names another item
- **WHEN** an update for recipe X carries a body whose fields name a different recipe or household
- **THEN** only recipe X of the caller's household changes, and no other item or household is affected

#### Scenario: Backend fields stay
- **WHEN** a recipe created at `2026-12-18T09:00:00.000Z` is updated at `2026-12-18T09:05:00.000Z`
- **THEN** the response has the same UUID, the created time `2026-12-18T09:00:00.000Z` and the updated time `2026-12-18T09:05:00.000Z`

### Requirement: Created items belong to the caller's household
A created item SHALL belong to the household of the user whose access token sent the request. Its UUID, household, and created and updated times SHALL be set by the backend and SHALL NOT be taken from the request body.

#### Scenario: Body names another household
- **WHEN** a member of household A creates a recipe with a body that names household B
- **THEN** the recipe is created in household A, and household B is unchanged

### Requirement: Success responses
A successful create SHALL return 201 with the whole new item. A successful update SHALL return 200 with the whole updated item. A successful delete SHALL return 204 with an empty body. An operation that creates or changes several items in one request, such as assigning a recipe to several days or generating the shopping list, SHALL have its success status and body, and how a rejection names the affected item, defined in its feature spec.

#### Scenario: Create
- **WHEN** a recipe is created
- **THEN** the response is 201 and contains the recipe with its UUID and created time

#### Scenario: Update
- **WHEN** a recipe is updated
- **THEN** the response is 200 and contains the whole updated recipe

#### Scenario: Delete
- **WHEN** a recipe is deleted
- **THEN** the response is 204 with an empty body

### Requirement: Lists are returned whole
A list SHALL be returned whole, without pagination, in the order its feature spec defines. Data tied to dates, such as the plan, SHALL be requested for a date range; the longest allowed range is defined by the feature that serves it.

#### Scenario: Recipe collection
- **WHEN** a household with 120 recipes loads its recipe collection
- **THEN** one response contains all 120 recipes

### Requirement: Creates are not resent automatically
The app SHALL NOT resend a create request on its own, including after a timeout or a lost response. It SHALL report the failure to the user, who decides what to do after reloading. This applies to every layer of the app, including the HTTP engine's own connection retries and any retry plugin, and equally to sign-in and token refresh requests. The HTTP engines' own retries SHALL be off or SHALL never resend these requests.

#### Scenario: Lost response
- **WHEN** the app sends a create request and gets no response
- **THEN** the app shows an error and does not send the request again on its own

#### Scenario: Server error on create
- **WHEN** the app sends a create request and gets a 5xx response
- **THEN** the app shows an error and does not send the request again on its own

#### Scenario: Connection drops after sending
- **WHEN** the connection drops after the app has sent a create or sign-in request and before any response arrives
- **THEN** the server receives the request exactly once
