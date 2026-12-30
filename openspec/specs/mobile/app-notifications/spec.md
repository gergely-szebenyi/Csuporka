# mobile/app-notifications Specification

## Purpose

Defines when the app asks for the permission to send reminders, what the user can set about the daily reminder, and what happens when they tap on one.

## Requirements

### Requirement: The reminder is explained before the system asks
After the first sign-in on a device the app SHALL explain the reminder once, before the system's own question. It SHALL NOT appear when the system has nothing to ask.

#### Scenario: First sign-in
- **GIVEN** a device on which the system has not asked yet
- **WHEN** the user signs in for the first time
- **THEN** the app shows "Szóljunk, ha üres napok vannak?" and no system window

#### Scenario: Second sign-in
- **GIVEN** the user has answered the explanation
- **WHEN** they sign out and sign in again
- **THEN** the Tervező tab is shown without the explanation

#### Scenario: Nothing to ask
- **WHEN** the user signs in for the first time on Android 12
- **THEN** the explanation is not shown

### Requirement: The user decides about the reminder
"Értesítések bekapcsolása" SHALL open the system's question. "Most nem" SHALL turn the reminder off without it. After either, the app SHALL show the Tervező tab.

#### Scenario: Not now
- **WHEN** the user taps "Most nem"
- **THEN** the system asks nothing, and the settings show the reminder turned off

#### Scenario: Refused in the system's window
- **WHEN** the user taps "Értesítések bekapcsolása" and refuses in the system's window
- **THEN** the Tervező tab is shown, and the settings say that the phone blocks the notifications

### Requirement: The profile leads to the settings
The Profil tab SHALL have a row "Értesítések" that shows the reminder's time, or "Kikapcsolva" when it is off, and opens the settings.

#### Scenario: Reminder on
- **WHEN** the reminder is on at 10:00
- **THEN** the row shows "10:00"

### Requirement: The reminder can be turned off and on
The settings SHALL have a switch for the reminder, which is on by default. A change SHALL show at once. If saving fails, the switch SHALL go back and the app SHALL say so.

#### Scenario: Saving fails
- **WHEN** the user turns the reminder off and saving fails
- **THEN** the switch is on again and a message says that it was not saved

### Requirement: The time is chosen in steps of five minutes
The reminder's time SHALL be 10:00 by default. The user SHALL be able to choose any hour, and minutes in steps of 5. The new time SHALL count only after "Mentés". While the reminder is off, the time SHALL NOT be changeable.

#### Scenario: New time
- **WHEN** the user chooses 8:35 and taps "Mentés"
- **THEN** the settings show "8:35"

#### Scenario: Closed without saving
- **WHEN** the user chooses 8:35 and closes the sheet
- **THEN** the settings still show the earlier time

### Requirement: The time can be chosen with a screen reader
The hour and the minute SHALL each be announced with their value and SHALL be changeable without a drag.

#### Scenario: Screen reader
- **WHEN** a screen reader user raises the hour from 10
- **THEN** it announces 11

### Requirement: A blocked phone is shown
When the phone blocks the app's notifications, the settings SHALL say so and lead to the phone's settings, and the switch and the time SHALL NOT be changeable. When the user comes back after allowing them, the settings SHALL work without a restart.

#### Scenario: Blocked
- **WHEN** the notifications are turned off in the phone's settings and the user opens the app's settings
- **THEN** they see "Beállítások megnyitása", and the switch cannot be used

### Requirement: A tap on a reminder opens the planner
A tap on a reminder SHALL open the app on the Tervező tab's first screen. Without a session the sign-in SHALL come first.

#### Scenario: Another tab was open
- **GIVEN** the app is in the background on the Profil tab
- **WHEN** the user taps a reminder
- **THEN** the Tervező tab is selected and shows its first screen
