# contract-validation Specification

## Purpose

Defines the contract's shared validators: which requests they check, what they return, and how the backend and the app use them, so that both sides apply the field rules of the domain specs identically.

## Requirements

### Requirement: Both sides check requests with the contract's validators
The backend and the app SHALL check the field rules of a recipe, sign-in or refresh request with the contract's validator for that request, and SHALL NOT check them a second way. The backend SHALL answer a request whose validator returns field errors with 400 `VALIDATION_FAILED` carrying exactly those field errors. The app SHALL NOT send such a request, as `specs/contract/domain-household/spec.md`, requirement "Field rules are checked on both sides", requires.

#### Scenario: Backend reports the validator's errors
- **WHEN** the backend receives a recipe whose name has 101 characters and whose third ingredient line has an empty name
- **THEN** the response is 400 `VALIDATION_FAILED` and its field errors are exactly the ones the validator returns for that recipe

#### Scenario: App and backend agree
- **WHEN** the app's validator returns no field error for a recipe
- **THEN** the backend's check of the same recipe returns no field error either

### Requirement: A valid request has no field errors
A validator SHALL return no field error for a request that breaks no field rule.

#### Scenario: Recipe at every limit
- **WHEN** a recipe is checked with a name of 100 characters, a description of 5000 characters, 50 ingredient lines each with a quantity of 20 and a name of 100 characters, and all six categories once each
- **THEN** the validator returns no field error

#### Scenario: Recipe with only a name
- **WHEN** a recipe is checked with the name `Bableves`, the description `""`, no ingredient lines and no categories
- **THEN** the validator returns no field error

### Requirement: The recipe validator checks every recipe field rule
The recipe validator SHALL report every break of the field rules of `specs/contract/domain-recipe/spec.md` that a readable request can carry: an empty or too long text, too many ingredient lines, a repeated category. It SHALL use the codes, paths and limits of `specs/contract/api-errors/spec.md`, and count text as `specs/contract/api-conventions/spec.md`, "Text length is counted the same on both sides", defines.

#### Scenario: Name of 101 characters
- **WHEN** a recipe is checked with a name of 101 characters
- **THEN** the validator returns one field error for the name with the code `TOO_LONG` and the maximum 100

#### Scenario: Name with an emoji
- **WHEN** a recipe is checked with a name of 99 letters and one emoji
- **THEN** the validator returns one field error for the name with the code `TOO_LONG` and the maximum 100

#### Scenario: Name of only no-break spaces
- **WHEN** a recipe is checked with a name of two no-break spaces (U+00A0)
- **THEN** the validator returns one field error for the name with the code `REQUIRED`

#### Scenario: Description of only spaces
- **WHEN** a recipe is checked with a description of three spaces
- **THEN** the validator returns no field error for the description

#### Scenario: 51 ingredient lines
- **WHEN** a recipe is checked with 51 valid ingredient lines
- **THEN** the validator returns one field error for the ingredient list with the code `TOO_MANY` and the maximum 50

#### Scenario: Quantity too long
- **WHEN** a recipe is checked whose first ingredient line has a quantity of 21 characters
- **THEN** the validator returns one field error for that line's quantity with the code `TOO_LONG` and the maximum 20

#### Scenario: Category three times
- **WHEN** a recipe is checked with the categories `MEAT`, `MEAT`, `MEAT`
- **THEN** the validator returns a `DUPLICATE` field error for the second and for the third copy

### Requirement: Field errors come in a fixed order
A validator SHALL return its field errors in the order of the fields in the request, and the errors of list items in the order of their index. A field's own error SHALL come before the errors of its items.

#### Scenario: Errors in several fields
- **WHEN** a recipe is checked with the name `""`, 51 ingredient lines of which the third has an empty name, and the categories `FISH`, `FISH`
- **THEN** the field errors are, in this order: the name `REQUIRED`, the ingredient list `TOO_MANY`, the third line's name `REQUIRED`, the second category `DUPLICATE`

#### Scenario: Same request twice
- **WHEN** the same invalid recipe is checked twice
- **THEN** both results are equal, in the same order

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
