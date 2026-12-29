# Spec Delta

## ADDED Requirements

### Requirement: A user may have a name and an email address
A user MAY have a name of 1 to 100 characters and an email address, both taken from the sign-in provider. Either SHALL be `null` when it is not known. They SHALL be used only for display. The address that Apple creates for a user who hides their email SHALL be treated like any other address.

#### Scenario: No name known
- **WHEN** a person signs in for the first time and neither the token nor the request holds a name
- **THEN** the sign-in succeeds and the user's name is `null`

#### Scenario: Hidden email
- **WHEN** a person signs in with Apple and the token's email is `abc123@privaterelay.appleid.com`
- **THEN** that is the user's email address

### Requirement: Sign-in updates the name and email address
At every sign-in the email address SHALL be taken from the provider's token. The name SHALL be taken from the token for Google and from the sign-in request for Apple. A value that is present SHALL replace the stored one; a missing or blank value SHALL leave the stored one unchanged. A name in the request of a Google sign-in SHALL be ignored.

#### Scenario: Name changed at Google
- **GIVEN** a user named `Teszt Elek`
- **WHEN** they sign in with a Google token whose name is `Teszt Elek Jr.`
- **THEN** their name is `Teszt Elek Jr.`

#### Scenario: Second sign-in with Apple
- **GIVEN** a user whose first Apple sign-in sent the name `Teszt Elek`
- **WHEN** they sign in with Apple again and the request's name is `null`
- **THEN** their name is still `Teszt Elek`

#### Scenario: Token without an email
- **GIVEN** a user with the email address `teszt.elek@example.com`
- **WHEN** they sign in with a token that has no email
- **THEN** their email address is unchanged

#### Scenario: Name sent with a Google sign-in
- **WHEN** a sign-in sends a Google token with the name `Teszt Elek` and the request's name is `Valaki Más`
- **THEN** the user's name is `Teszt Elek`

### Requirement: The app passes on the name Apple gives
When Apple gives the app the user's name during a sign-in, the app SHALL send it as the name of that sign-in request. In every other sign-in request the name SHALL be `null`.

#### Scenario: First sign-in with Apple
- **WHEN** Apple gives the app the name `Teszt Elek` during a sign-in
- **THEN** the sign-in request's name is `Teszt Elek`

#### Scenario: Sign-in with Google
- **WHEN** the user signs in with Google
- **THEN** the sign-in request's name is `null`

### Requirement: The profile shows the signed-in user
The profile SHALL hold the name, the email address and the sign-in provider of the user who asks for it, and of nobody else.

#### Scenario: Reading the profile
- **GIVEN** a user who signed in with Google as `Teszt Elek`, `teszt.elek@example.com`
- **WHEN** they read their profile
- **THEN** it holds that name, that address and the provider `GOOGLE`

#### Scenario: Nothing known
- **GIVEN** a user without a name and an email address
- **WHEN** they read their profile
- **THEN** both fields are present with the value `null`
