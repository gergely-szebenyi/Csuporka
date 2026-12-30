# app-components Specification

## Purpose

Defines how the app's shared building blocks behave wherever a feature uses them: buttons, icon buttons, fields, the toggle, dialogs and sheets, toasts, pull to refresh, shopping items and the loading state. Their look is the one on the Figma page "🍯 Design System".

## Requirements

### Requirement: Every control has a touch area of at least 48 by 48

Every tappable element of the shared components SHALL react to touches in an area at least 48 by 48 points, as the Figma rule "touch target 48" says, even where it is drawn smaller, such as the 44-point icon button.

#### Scenario: Icon button
- **WHEN** the user taps 2 points outside the drawn edge of an icon button
- **THEN** the icon button reacts as if its drawn area had been tapped

### Requirement: A disabled button cannot be used

A disabled button of any variant SHALL take the look of the Figma "Disabled" button in its own size, SHALL NOT react to taps, and SHALL be announced as disabled by screen readers. Buttons have no loading state.

#### Scenario: Tapping a disabled button
- **GIVEN** a disabled Danger button
- **WHEN** the user taps it
- **THEN** nothing happens, and the button looks like the Figma "Disabled" button

#### Scenario: Enabling a button again
- **GIVEN** a disabled Primary button
- **WHEN** the feature enables it
- **THEN** the button takes the Primary look and a tap on it is reported to the feature

### Requirement: Icon-only buttons have an accessible label

Every button that shows only an icon SHALL have a label that screen readers announce. The top bar's back button SHALL be labelled "Vissza" and its close button "Bezárás". Every other icon-only button SHALL carry the label its feature gives.

#### Scenario: Back button in the top bar
- **WHEN** a screen reader focuses the top bar's back button
- **THEN** it announces "Vissza" as a button

#### Scenario: Close button in the top bar
- **WHEN** a screen reader focuses the top bar's close button
- **THEN** it announces "Bezárás" as a button

### Requirement: A field shows its label and its error

A text field SHALL show its label above the input and SHALL take the typed text. When its feature marks it as wrong, the field SHALL show the error look and the feature's message below it, and screen readers SHALL announce the message with the field.

#### Scenario: Field with an error
- **GIVEN** a field with a label
- **WHEN** the feature marks it as wrong with a message
- **THEN** the message is shown below the field, and a screen reader focusing the field announces the label and the message

#### Scenario: Typing into a field
- **WHEN** the user types "Teszt család" into a field
- **THEN** the field shows "Teszt család" and reports it to the feature

### Requirement: The toggle switches between on and off

Tapping an enabled toggle SHALL switch it between on and off and report the new state to its feature. A disabled toggle SHALL NOT change. Screen readers SHALL announce the toggle as a switch with its state.

#### Scenario: Switching on
- **GIVEN** an enabled toggle that is off
- **WHEN** the user taps it
- **THEN** the toggle is on and its feature is told so

#### Scenario: Disabled toggle
- **GIVEN** a disabled toggle that is off
- **WHEN** the user taps it
- **THEN** the toggle stays off

### Requirement: A dialog closes through its buttons, a tap outside or back

A dialog SHALL report a tap on each of its buttons to its feature. A tap outside the dialog and the Android back button SHALL close it and count as its cancel button.

#### Scenario: Confirming
- **GIVEN** a dialog with the buttons "Mégse" and "Törlés"
- **WHEN** the user taps "Törlés"
- **THEN** the feature is told that "Törlés" was chosen

#### Scenario: Tapping outside
- **GIVEN** an open dialog
- **WHEN** the user taps outside it
- **THEN** the dialog closes and the feature is told it was cancelled

### Requirement: A sheet slides up and closes by drag, tap outside or back

In a window narrower than 600dp, a sheet SHALL slide up from the bottom of the screen in 250 ms. Dragging it down, tapping outside it and the Android back button SHALL close it and count as its close button.

#### Scenario: Dragging down
- **GIVEN** an open sheet
- **WHEN** the user drags it down
- **THEN** the sheet closes and the feature is told it was closed

#### Scenario: Android back
- **GIVEN** an open sheet on Android
- **WHEN** the user presses back
- **THEN** the sheet closes and the screen behind it stays

### Requirement: A toast shows a message with an optional action

A toast SHALL show its feature's message and, when the feature gives one, an action. Tapping the action SHALL be reported to the feature. How long a toast stays is decided by the feature that shows it.

#### Scenario: Undo action
- **GIVEN** a toast with the action "Visszavonás"
- **WHEN** the user taps "Visszavonás"
- **THEN** the feature is told that the action was chosen

### Requirement: Pulling down starts a refresh

On a screen that supports it, pulling the content down past the threshold SHALL start a refresh. While pulling and while the refresh runs, the screen SHALL show the Figma refresh indicator with the text "Frissítés…"; the indicator SHALL NOT spin. When the feature reports the refresh finished, the indicator SHALL go away.

#### Scenario: Pull past the threshold
- **WHEN** the user pulls the content down past the threshold and lets go
- **THEN** the feature is told to refresh, and the indicator stays until the feature reports the refresh finished

#### Scenario: Short pull
- **WHEN** the user pulls the content down less than the threshold and lets go
- **THEN** no refresh starts and the indicator goes away

### Requirement: The whole shopping item row checks and unchecks it

Tapping anywhere on a shopping item row SHALL check an unchecked item and uncheck a checked one, and report the new state to its feature. Screen readers SHALL announce the row as one checkbox with the item's name and state. The row SHALL be at least 48 points high. The check mark SHALL draw itself in 180 ms when the user checks the item; an item that is already checked when it appears SHALL show the finished check.

#### Scenario: Tapping the name
- **GIVEN** an unchecked shopping item "Lencse"
- **WHEN** the user taps the word "Lencse"
- **THEN** the item is checked and its feature is told so

#### Scenario: Screen reader
- **WHEN** a screen reader focuses a checked shopping item "Lencse"
- **THEN** it announces one checkbox named "Lencse" that is checked

### Requirement: A list row with a toggle switches as a whole

Tapping anywhere on a list row that shows a toggle SHALL turn its setting on or off and report the new state to its feature. Screen readers SHALL announce the row as one switch with its title and state.

#### Scenario: Tapping the title
- **GIVEN** a list row "Értesítések" whose toggle is off
- **WHEN** the user taps the word "Értesítések"
- **THEN** the toggle is on and its feature is told so

### Requirement: The loading state is a pot of moving honey with a caption

The loading state SHALL show the Figma half-full pot and its feature's caption. A wave SHALL run along the honey's top from left to right at the drawn level, one wave length in 1.5 seconds, for as long as the loading state is shown. Under reduced motion the honey SHALL stay still, as Figma draws it. Screen readers SHALL announce only the caption.

#### Scenario: Loading the week
- **GIVEN** a feature shows the loading state with the caption "Betöltjük a hetet…"
- **WHEN** the screen is shown
- **THEN** the pot and the caption are visible, and a wave runs along the honey from left to right

#### Scenario: Reduced motion
- **GIVEN** the device asks for reduced motion
- **WHEN** a feature shows the loading state
- **THEN** the honey stays still, as Figma draws it

### Requirement: Sheets are cards in a wide window

In a window 600dp wide or wider, a sheet SHALL be a card in the middle of the window (Figma `61:3654`), at most 520dp wide, and SHALL appear without moving. A tap outside it, back on Android, and its handle for screen readers SHALL close it.

#### Scenario: Tablet
- **GIVEN** a window 820dp wide
- **WHEN** a sheet opens
- **THEN** it is 520dp wide, with equal space on its left and right, and does not touch the window's bottom edge

#### Scenario: Tap outside
- **GIVEN** an open sheet in a window 820dp wide
- **WHEN** the user taps outside it
- **THEN** it closes
