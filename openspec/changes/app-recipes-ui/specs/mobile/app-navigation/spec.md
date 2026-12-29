# Spec Delta

## MODIFIED Requirements

### Requirement: Tabs without a feature show a placeholder

Until a feature chunk replaces it, each tab's screen SHALL show the Figma paper background with only the tab's own label in the middle of the screen. The Profil tab's placeholder SHALL also show, below its label, the row "Receptek", which opens the recipe collection.

#### Scenario: Placeholder of the Bevásárlás tab
- **WHEN** the user selects the Bevásárlás tab
- **THEN** the screen shows the paper background with the text "Bevásárlás" in its middle and nothing else

#### Scenario: Placeholder of the Profil tab
- **WHEN** the user selects the Profil tab
- **THEN** the screen shows the paper background with the text "Profil" in its middle, the row "Receptek" below it, and nothing else
