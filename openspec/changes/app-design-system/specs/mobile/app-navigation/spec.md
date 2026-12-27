# Spec Delta

## MODIFIED Requirements

### Requirement: The app has three top-level tabs

The app SHALL have exactly three top-level tabs, labelled Bevásárlás, Tervező and Profil, as in the Figma file named in `mobile/AGENTS.md` (page "🍯 Design System", the "Bottom Nav" and "Nav Rail" components). Each tab SHALL show its Figma icon above its label: the basket for Bevásárlás, the person for Profil, and for Tervező the pot in a raised circle (the "Nav Pot Item"). Screen readers SHALL announce each tab by its label only.

#### Scenario: Tabs on launch
- **WHEN** the app is launched
- **THEN** the tabs Bevásárlás, Tervező and Profil are visible, and no other top-level tab is

#### Scenario: Icons in the bottom bar
- **GIVEN** a window 393dp wide
- **WHEN** the app is shown
- **THEN** each tab shows its icon above its label, and the Tervező tab shows the pot in a circle that rises above the bar

#### Scenario: Screen reader on a tab
- **WHEN** a screen reader focuses the Bevásárlás tab
- **THEN** it announces "Bevásárlás" as a tab, without a separate name for the icon

### Requirement: Tabs without a feature show a placeholder

Until a feature chunk replaces it, each tab's screen SHALL show the Figma paper background with only the tab's own label in the middle of the screen.

#### Scenario: Placeholder of the Profil tab
- **WHEN** the user selects the Profil tab
- **THEN** the screen shows the paper background with the text "Profil" in its middle and nothing else
