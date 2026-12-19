# contract-serialization Specification

## Purpose

Defines how the shared contract turns its types into JSON and back: the one configuration the app uses, the exact forms it writes, what it refuses to read, and the tests that guard the wire format.

## Requirements

### Requirement: The app uses the contract's JSON configuration
The contract SHALL provide one JSON configuration, and the app SHALL read and write every request and response body of the API with it, unchanged. How the backend writes and reads JSON is defined in `specs/contract/api-conventions/spec.md`, requirement "Fixed-list keys are the same on both sides".

#### Scenario: Same configuration in the tests and in the app
- **WHEN** the contract's tests encode a contract type and the app encodes the same value for a request
- **THEN** both produce the same JSON text

### Requirement: Written forms match the API conventions
The contract's serializer SHALL write every timestamp, calendar day, time of day and UUID exactly in the form defined in `specs/contract/api-conventions/spec.md`, requirements "Timestamps are UTC with milliseconds", "Calendar days and times of day are in Budapest time" and "UUIDs are lowercase and case-insensitive".

#### Scenario: Timestamp with more precision
- **WHEN** a timestamp of 09:15:30.123456789 UTC on 18 December 2026 is written
- **THEN** it is written as `2026-12-18T09:15:30.123Z`

#### Scenario: Timestamp on a whole second
- **WHEN** a timestamp of exactly 09:15:30 UTC on 18 December 2026 is written
- **THEN** it is written as `2026-12-18T09:15:30.000Z`

#### Scenario: Calendar day and time of day
- **WHEN** the calendar day 18 December 2026 and the time of day ten in the morning are written
- **THEN** they are written as `2026-12-18` and `10:00`

#### Scenario: UUID
- **WHEN** a UUID is written
- **THEN** it is written in lowercase canonical form

### Requirement: Timestamps are read only in the written form
The contract's serializer SHALL read a timestamp only when it has exactly the form it writes: UTC with exactly three digits of milliseconds and a `Z` suffix. Any other form SHALL fail to read.

#### Scenario: Timestamp without milliseconds
- **WHEN** the timestamp `2026-12-18T09:15:30Z` is read
- **THEN** reading fails

#### Scenario: Timestamp with an offset
- **WHEN** the timestamp `2026-12-18T10:15:30.123+01:00` is read
- **THEN** reading fails

#### Scenario: Timestamp with six digits
- **WHEN** the timestamp `2026-12-18T09:15:30.123456Z` is read
- **THEN** reading fails

### Requirement: Calendar days and times of day are read only in the written form
The contract's serializer SHALL read a calendar day only as `YYYY-MM-DD` and a time of day only as `HH:mm` on a 24-hour clock. Any other form, and any date or time that does not exist, SHALL fail to read.

#### Scenario: Time of day with seconds
- **WHEN** the time of day `10:00:00` is read
- **THEN** reading fails

#### Scenario: Calendar day with a time
- **WHEN** the calendar day `2026-12-18T00:00` is read
- **THEN** reading fails

#### Scenario: Day that does not exist
- **WHEN** the calendar day `2026-02-30` is read
- **THEN** reading fails

### Requirement: UUIDs are read in any letter case
The contract's serializer SHALL read a UUID in canonical form written in any letter case as the same UUID. A text that is not a UUID in canonical form SHALL fail to read.

#### Scenario: Uppercase UUID
- **WHEN** a UUID written in uppercase is read and written again
- **THEN** it is written in lowercase

#### Scenario: Not a UUID
- **WHEN** the UUID `not-a-uuid` is read
- **THEN** reading fails

### Requirement: Missing fields and unexpected nulls fail to read
Reading SHALL fail when a field that a contract type documents is missing, or holds `null` where the type does not allow it. No field SHALL get a value the JSON did not carry. A field documented as nullable SHALL be written as `null` when it has no value, never left out.

#### Scenario: Missing list
- **WHEN** an error response without its list of field errors is read
- **THEN** reading fails

#### Scenario: Null in a required field
- **WHEN** an error response whose code is `null` is read
- **THEN** reading fails

#### Scenario: Field error without limits
- **WHEN** a field error with the code `REQUIRED` is written
- **THEN** its minimum and maximum are written as `null`

### Requirement: Unknown fields are skipped when read
The contract's serializer SHALL skip fields it does not know and read the rest as usual, as defined in `specs/contract/api-conventions/spec.md`, requirement "Unknown fields are ignored".

#### Scenario: Standard problem fields
- **WHEN** an error response that also carries the problem fields `type` and `instance` is read
- **THEN** it is read as usual, and writing it again leaves both fields out

### Requirement: Fixed-list keys are read exactly
The contract's serializer SHALL read a fixed-list value, such as a category, a unit or an error code, only when it is exactly one of the keys of its list, compared case-sensitively. Any other value SHALL fail to read.

#### Scenario: Key in another letter case
- **WHEN** the unit `decagram` is read
- **THEN** reading fails

#### Scenario: Unknown error code
- **WHEN** an error response with the code `TEAPOT` is read
- **THEN** reading fails

### Requirement: Error codes are complete
The contract SHALL carry every error code and every field error code defined in `specs/contract/api-errors/spec.md`, and no other. A change that adds an error code to a spec SHALL add it to the contract in the same change.

#### Scenario: Codes of the error spec
- **WHEN** the error codes of the contract are compared with the codes in `specs/contract/api-errors/spec.md`
- **THEN** both name the same error codes and the same field error codes

### Requirement: Every contract type has an exact-JSON test
Every contract type that is sent as JSON SHALL have a test with its exact expected JSON text. The test SHALL check that a value is written as exactly that text and that the text is read back as an equal value. These tests SHALL run on the JVM and on the iOS simulator.

#### Scenario: Renamed field
- **WHEN** a field of a contract type is renamed
- **THEN** that type's exact-JSON test fails

#### Scenario: Tests on both platforms
- **WHEN** a developer runs `./gradlew build` inside `contract/` on a Mac with Xcode
- **THEN** the exact-JSON tests run on the JVM and on the iOS simulator and pass
