# app-navigation Specification

## Purpose

Defines how the user moves between the app's top-level areas: the tabs and their order, the start tab, the bottom bar and the rail, how each tab keeps its place, how back works, and what a tab shows before its feature exists.

## Requirements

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

### Requirement: The app starts on the Tervező tab

The app SHALL open on the Tervező tab every time it is launched fresh.

#### Scenario: Fresh launch
- **WHEN** the app is launched without any saved state
- **THEN** the Tervező tab is selected and its screen is shown

### Requirement: Narrow windows show a bottom bar

When the window is narrower than 600dp, the app SHALL show the tabs in a bar at the bottom of the screen, from left to right: Bevásárlás, Tervező, Profil.

#### Scenario: Phone in portrait
- **GIVEN** a window 393dp wide
- **WHEN** the app is shown
- **THEN** the tabs are in a bottom bar in the order Bevásárlás, Tervező, Profil

### Requirement: Wide windows show a navigation rail

When the window is 600dp wide or wider, the app SHALL show the tabs in a rail at the left edge of the screen, from top to bottom: Tervező, Bevásárlás, Profil, and SHALL show no bottom bar.

#### Scenario: Tablet in portrait
- **GIVEN** a window 820dp wide
- **WHEN** the app is shown
- **THEN** the tabs are in a rail on the left in the order Tervező, Bevásárlás, Profil, and there is no bottom bar

#### Scenario: Window resized across 600dp
- **GIVEN** the app is shown in a window 400dp wide with the Profil tab selected
- **WHEN** the window becomes 700dp wide
- **THEN** the tabs move into the rail and Profil stays selected

### Requirement: Selecting a tab shows its screen

Selecting a tab that is not active SHALL show that tab's screen and mark that tab as selected.

#### Scenario: Switch from Tervező to Bevásárlás
- **GIVEN** the Tervező tab is selected
- **WHEN** the user selects Bevásárlás
- **THEN** the Bevásárlás screen is shown and Bevásárlás is the selected tab

### Requirement: Each tab keeps its place

Each tab SHALL keep its own history of screens. When the user leaves a tab and comes back to it, the tab SHALL show the screen and scroll position it had when the user left.

#### Scenario: Returning to a tab with an open sub-screen
- **GIVEN** the user opened a sub-screen in one tab and then selected another tab
- **WHEN** the user selects the first tab again
- **THEN** the sub-screen is shown as it was left

### Requirement: Tapping the active tab returns to its root

Selecting the tab that is already selected SHALL show that tab's first screen and drop the screens opened on top of it in that tab.

#### Scenario: Re-tapping the active tab on a sub-screen
- **GIVEN** a sub-screen is open in the selected tab
- **WHEN** the user selects that tab again
- **THEN** the tab's first screen is shown

#### Scenario: Re-tapping the active tab at its root
- **GIVEN** the selected tab shows its first screen
- **WHEN** the user selects that tab again
- **THEN** the same screen stays shown and nothing else changes

### Requirement: Android back returns to Tervező before leaving

On Android, pressing back at the first screen of the Bevásárlás or Profil tab SHALL select the Tervező tab. Pressing back at the first screen of the Tervező tab SHALL leave the app.

#### Scenario: Back from the Profil tab's root
- **GIVEN** the Profil tab is selected and shows its first screen
- **WHEN** the user presses the Android back button
- **THEN** the Tervező tab is selected and its screen is shown

#### Scenario: Back from the Tervező tab's root
- **GIVEN** the Tervező tab is selected and shows its first screen
- **WHEN** the user presses the Android back button
- **THEN** the app is left

### Requirement: Tabs without a feature show a placeholder

Until a feature chunk replaces it, each tab's screen SHALL show the Figma paper background with only the tab's own label in the middle of the screen.

#### Scenario: Placeholder of the Profil tab
- **WHEN** the user selects the Profil tab
- **THEN** the screen shows the paper background with the text "Profil" in its middle and nothing else

### Requirement: The selected tab survives a configuration change

The selected tab and each tab's place SHALL stay the same when the device is rotated or the system recreates the screen.

#### Scenario: Rotation on the Bevásárlás tab
- **GIVEN** the Bevásárlás tab is selected
- **WHEN** the device is rotated
- **THEN** the Bevásárlás tab is still selected and its screen is shown
