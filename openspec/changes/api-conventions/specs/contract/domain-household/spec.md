# Spec Delta

## MODIFIED Requirements

### Requirement: Field rules are checked on both sides
Clients SHALL NOT send data that breaks a field rule in the domain specs: a required text or list left empty, a value outside its limits, or a value outside its fixed list. The backend SHALL check the same rules and store no part of a rejected request. It SHALL reject an empty required value or a value outside its limits with a validation error naming the field, and a value outside its fixed list as a malformed request, as defined in `specs/contract/api-errors/spec.md`.

#### Scenario: Client blocks invalid data
- **WHEN** a user enters a recipe name of 101 characters
- **THEN** the client does not send the request

#### Scenario: Backend rejects invalid data
- **WHEN** the backend receives a recipe with an ingredient line whose quantity is `""`
- **THEN** the request is rejected with 400 `VALIDATION_FAILED` and a `REQUIRED` field error for that line's quantity, and nothing is stored
