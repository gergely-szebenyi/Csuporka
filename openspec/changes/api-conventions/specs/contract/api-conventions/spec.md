# Spec Delta

## Purpose

Defines how every Csuporka API endpoint behaves on the wire: versioning, formats of dates, UUIDs and empty values, how unknown data is treated, what successful requests return, and the limits every request shares.

## ADDED Requirements

### Requirement: Endpoints share a versioned base path
Every API endpoint SHALL live under `/api/v1`. A change that breaks existing clients SHALL be published under a new major version path, such as `/api/v2`, and SHALL NOT change an endpoint under `/api/v1`.

#### Scenario: Endpoint path
- **WHEN** the app calls any endpoint of the current API
- **THEN** the path starts with `/api/v1/`

### Requirement: A version changes only by addition
Within one major version, only additive changes SHALL be made: a new endpoint, a new response field, a new error code or a new key in a fixed list. Every other change to an existing endpoint, such as removing, renaming or adding a request field, or changing a field's type or meaning, SHALL need a new major version.

#### Scenario: New response field
- **WHEN** the backend adds a field to a response within v1
- **THEN** an app built before the change keeps working, because it ignores the unknown field

#### Scenario: Renamed field
- **WHEN** a response field needs a new name
- **THEN** the renamed field is published only under a new major version path

### Requirement: Field names follow the contract
Every JSON field name SHALL be the name of the matching property in the Kotlin contract types, written in camelCase. Neither side SHALL rename a field on the wire.

#### Scenario: Property name on the wire
- **WHEN** a contract type has the property `createdAt`
- **THEN** the JSON field is `createdAt`

### Requirement: Timestamps are UTC with milliseconds
Every timestamp SHALL be sent as an ISO 8601 string in UTC with exactly three digits of milliseconds and a `Z` suffix.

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

### Requirement: Documented fields are always present
Every field a contract type documents SHALL be present in every request and response. An empty text SHALL be sent as `""` and an empty list as `[]`. `null` SHALL be sent only in a field that a spec documents as nullable, and SHALL mean that the value does not exist.

#### Scenario: Recipe without a description
- **WHEN** a recipe without a description is returned
- **THEN** its description field is present with the value `""`

#### Scenario: Personal household
- **WHEN** a personal household is returned
- **THEN** its name field is present with the value `null`, as documented in `specs/contract/domain-household/spec.md`, requirement "Only shared households have a name"

### Requirement: Unknown fields are ignored
The backend SHALL ignore request fields it does not know, and the app SHALL ignore response fields it does not know. Neither SHALL reject a message because of an unknown field.

#### Scenario: Unknown request field
- **WHEN** the backend receives a valid recipe with an extra field `color`
- **THEN** the recipe is accepted and `color` is not stored

#### Scenario: Unknown response field
- **WHEN** the app receives a response with a field it does not know
- **THEN** the app reads the rest of the response as usual

### Requirement: The app tolerates unknown fixed-list keys
When a response contains a key of a fixed list, such as a category or a unit, that the app does not know, the app SHALL NOT fail and SHALL read the rest of the response. Adding a key to a fixed list SHALL be an additive change.

#### Scenario: New unit
- **WHEN** an app built before a new unit key existed receives a recipe that uses it
- **THEN** the app shows the recipe and does not fail

### Requirement: UUIDs are lowercase and case-insensitive
The backend SHALL send every UUID in lowercase canonical form (8-4-4-4-12 hexadecimal digits with hyphens). It SHALL accept a UUID in any letter case and treat it as the same UUID.

#### Scenario: UUID in a response
- **WHEN** the backend returns a recipe
- **THEN** its UUID is in lowercase canonical form

#### Scenario: Uppercase UUID in a request
- **WHEN** the app requests a recipe by its UUID written in uppercase
- **THEN** the backend returns that recipe

### Requirement: Updates replace the whole item
An update SHALL send every field of the item, and the item SHALL be replaced as a whole with the values sent. A feature MAY define a separate endpoint that changes a single field, such as the checked state of a shopping list item.

#### Scenario: Update with an emptied description
- **WHEN** a recipe is updated with the description `""`
- **THEN** the stored recipe has no description

### Requirement: Success responses
A successful create SHALL return 201 with the whole new item. A successful update SHALL return 200 with the whole updated item. A successful delete SHALL return 204 with an empty body.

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
The app SHALL NOT resend a create request on its own, including after a timeout or a lost response. It SHALL report the failure to the user, who decides what to do after reloading.

#### Scenario: Lost response
- **WHEN** the app sends a create request and gets no response
- **THEN** the app shows an error and does not send the request again on its own

### Requirement: Request bodies are limited in size
A request body SHALL be at most 262,144 bytes. The backend SHALL reject a larger body with 413 `PAYLOAD_TOO_LARGE` without processing it, and nothing SHALL change.

#### Scenario: Body at the limit
- **WHEN** the backend receives an otherwise valid request body of 262,144 bytes
- **THEN** the body is not rejected for its size

#### Scenario: Body over the limit
- **WHEN** the backend receives a request body of 262,145 bytes
- **THEN** the request is rejected with 413 `PAYLOAD_TOO_LARGE` and nothing changes
