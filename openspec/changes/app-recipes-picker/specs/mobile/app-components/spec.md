# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
