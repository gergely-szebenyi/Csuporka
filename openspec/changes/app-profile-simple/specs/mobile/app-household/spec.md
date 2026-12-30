# Spec Delta

## MODIFIED Requirements

### Requirement: The profile shows the user and their household
The Profil tab SHALL show the user's name, email address and sign-in provider, and a row that opens the household's recipes, without their number. In a shared household it SHALL show the household's name, the number of members and each member. A missing name SHALL read "Névtelen felhasználó", and a missing address SHALL be left out.

#### Scenario: Shared household
- **WHEN** a member of `Teszt család`, which has 3 members, opens the Profil tab
- **THEN** they see the name `Teszt család`, "3 tag" and the 3 members

#### Scenario: No name known
- **WHEN** the user's name is `null`
- **THEN** the profile says "Névtelen felhasználó"

#### Scenario: Recipes
- **GIVEN** the household has 14 recipes
- **WHEN** the user opens the Profil tab
- **THEN** the row "Receptek" shows no number, and a tap on it opens the recipes
