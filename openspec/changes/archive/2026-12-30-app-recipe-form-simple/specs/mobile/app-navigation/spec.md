# Spec Delta

## MODIFIED Requirements

### Requirement: A change in one pane shows in the other

When a recipe that is open in the second pane is deleted in its form, the pane SHALL be closed when the form closes, and the screen beside it SHALL load again. A notification setting saved beside the profile SHALL show on the profile.

#### Scenario: Delete beside the collection
- **GIVEN** "Bableves" is open beside the collection
- **WHEN** the user deletes it in its form
- **THEN** the collection is shown without "Bableves" and without the pane

#### Scenario: New reminder time
- **WHEN** the user saves 11:30 beside the profile
- **THEN** the profile's row "Értesítések" says 11:30
