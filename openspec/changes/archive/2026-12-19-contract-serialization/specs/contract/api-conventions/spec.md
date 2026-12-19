# Spec Delta

## MODIFIED Requirements

### Requirement: Fixed-list keys are the same on both sides
A value of a fixed list, such as a category or a unit, SHALL be sent as exactly the key its domain spec names, such as `VEGETABLE_STEW` or `DECAGRAM`, compared case-sensitively. The backend's JSON settings SHALL write and read the same field names and keys as the contract's serializer, whatever annotations the contract types carry.

#### Scenario: Unit key on the wire
- **WHEN** a recipe with an ingredient line in dkg is returned
- **THEN** the unit is sent as `DECAGRAM`

#### Scenario: Key in another letter case
- **WHEN** a recipe is saved with the unit `decagram`
- **THEN** the request is rejected with 400 `MALFORMED_REQUEST`
