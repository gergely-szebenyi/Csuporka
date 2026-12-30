# Spec Delta

## ADDED Requirements

### Requirement: A task screen covers the tabs

While a screen that the user finishes or cancels is open, such as the recipe form, the app SHALL show neither the bottom bar nor the rail. When it closes, they SHALL be back with the same tab selected.

#### Scenario: Recipe form on a phone
- **GIVEN** a window 393dp wide with the recipe collection open
- **WHEN** the user taps "Új recept"
- **THEN** the form is shown without the bottom bar

#### Scenario: Recipe form on a tablet
- **GIVEN** a window 820dp wide with the recipe collection open
- **WHEN** the user opens the form and closes it again
- **THEN** the rail is hidden while the form is open, and is back afterwards with Profil selected
