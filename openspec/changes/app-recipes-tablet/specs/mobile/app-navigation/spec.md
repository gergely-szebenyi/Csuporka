# Spec Delta

## ADDED Requirements

### Requirement: Wide windows show two screens side by side

When the room beside the rail, divided by the text scale, is at least 680dp, a recipe opened from the planner or the collection and the notification settings opened from the profile SHALL appear beside the screen they were opened from. In a narrower window they SHALL cover it.

#### Scenario: Recipe beside the collection
- **GIVEN** a window 820dp wide with the recipe collection
- **WHEN** the user taps "Bableves"
- **THEN** the details of "Bableves" are shown beside the collection

#### Scenario: Another recipe
- **GIVEN** "Bableves" is open beside the collection
- **WHEN** the user taps "Gulyásleves"
- **THEN** the details of "Gulyásleves" take its place, and one step back closes them

#### Scenario: Nothing is open
- **WHEN** the recipe collection is shown in a wide window and no recipe is open
- **THEN** the collection stands alone in the middle

#### Scenario: Large text
- **WHEN** a window 820dp wide has a text scale of 1.5
- **THEN** a tapped recipe covers the collection

### Requirement: The planner has the shopping list beside it

In a window with room for two screens, the planner SHALL have the shopping list beside it, or the open recipe instead. When no day from today on has a recipe, the planner SHALL stand alone.

#### Scenario: Planned week
- **WHEN** the planner with a planned week is shown in a window 820dp wide
- **THEN** the shopping list is beside it

#### Scenario: Open and close a recipe
- **WHEN** the user taps a planned day and then goes back
- **THEN** the recipe takes the shopping list's place, and then the shopping list is there again

#### Scenario: Empty plan
- **WHEN** no day from today on has a recipe
- **THEN** the planner stands alone

### Requirement: Resizing keeps what is open

When the window gets narrower or wider, what is open SHALL stay open.

#### Scenario: Rotate and back
- **GIVEN** "Bableves" is open beside the collection
- **WHEN** the window becomes 500dp wide and then 820dp again
- **THEN** "Bableves" covers the collection first, and then stands beside it again

### Requirement: A change in one pane shows in the other

When a recipe is deleted in the second pane, the pane SHALL close and the screen beside it SHALL load again. A notification setting saved beside the profile SHALL show on the profile.

#### Scenario: Delete beside the collection
- **WHEN** the user deletes "Bableves" beside the collection
- **THEN** the pane closes and the collection no longer has "Bableves"

#### Scenario: New reminder time
- **WHEN** the user saves 11:30 beside the profile
- **THEN** the profile's row "Értesítések" says 11:30
