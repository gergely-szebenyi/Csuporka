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

Until a feature chunk replaces it, each tab's screen SHALL show the Figma paper background with only the tab's own label in the middle of the screen. The Profil tab's placeholder SHALL also show, below its label, the row "Receptek", which opens the recipe collection.

#### Scenario: Placeholder of the Bevásárlás tab
- **WHEN** the user selects the Bevásárlás tab
- **THEN** the screen shows the paper background with the text "Bevásárlás" in its middle and nothing else

#### Scenario: Placeholder of the Profil tab
- **WHEN** the user selects the Profil tab
- **THEN** the screen shows the paper background with the text "Profil" in its middle, the row "Receptek" below it, and nothing else

### Requirement: The selected tab survives a configuration change

The selected tab and each tab's place SHALL stay the same when the device is rotated or the system recreates the screen.

#### Scenario: Rotation on the Bevásárlás tab
- **GIVEN** the Bevásárlás tab is selected
- **WHEN** the device is rotated
- **THEN** the Bevásárlás tab is still selected and its screen is shown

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
