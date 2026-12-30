# Spec Delta

## ADDED Requirements

### Requirement: Past days are added a week at a time

Above the days the planner SHALL offer "korábbi napok" (Figma `25:402`). It SHALL add the seven days before the oldest shown day and bring them on the screen. It SHALL stay available above them, without a limit.

#### Scenario: First tap
- **GIVEN** today is Saturday, December 5
- **WHEN** the user taps "korábbi napok"
- **THEN** the days from November 28 to December 4 are shown above today

#### Scenario: Second tap
- **GIVEN** the days from November 28 are shown
- **WHEN** the user taps "korábbi napok" again
- **THEN** the days from November 21 are shown

### Requirement: A past day shows what was planned

A day before today SHALL show its recipe's name, or "nem volt tervezve" when it had none. A tap on a past day with a recipe SHALL open the recipe as from any other day.

#### Scenario: Past day without a recipe
- **WHEN** nothing was planned for December 1 and it is shown as a past day
- **THEN** it says "nem volt tervezve"

#### Scenario: Open a past recipe
- **WHEN** the user taps the past day on which "Gulyásleves" was planned
- **THEN** the details of "Gulyásleves" open, and going back leads to the same days

### Requirement: The header follows the days on the screen

The title, its date and the variety block SHALL describe the days on the screen. When the first one is a past day, the title SHALL be "Korábbi napok" with the dates of the seven days from it, and the variety SHALL be that of those seven days. Otherwise, and at the end of a scrolled list, they SHALL describe the seven days from today.

#### Scenario: Past days on the screen
- **WHEN** November 28 is the first day on the screen
- **THEN** the title is "Korábbi napok" with "nov. 28. – dec. 4.", and the variety counts the recipes of those days

#### Scenario: Back at today
- **WHEN** the user scrolls down until today is the first day on the screen
- **THEN** the title is "Ez a hét" again with today's date

#### Scenario: End of the list on a high screen
- **GIVEN** the screen is so high that a past day is still visible at the end of the list
- **WHEN** the user scrolls to the end
- **THEN** the title is "Ez a hét" with today's date

### Requirement: The header leaves room for the days

The header SHALL stay in place while the days scroll. In a window that is low for the user's text size it SHALL scroll away with them.

#### Scenario: Usual phone
- **WHEN** the user scrolls the days on a phone held upright with the normal text size
- **THEN** the title and the variety block stay in place

#### Scenario: Largest text
- **WHEN** the user scrolls the days on a phone with the largest text size
- **THEN** the title and the variety block scroll away

### Requirement: Past weeks are separated by name

Before the Monday of the current week the planner SHALL show "Ez a hét", before the Monday of the week before it "Múlt hét", each with the week's dates, and before older Mondays only the dates. The first day of the list SHALL have nothing before it.

#### Scenario: This week starts among the past days
- **WHEN** today is Saturday, December 5 and the days from November 28 are shown
- **THEN** "Ez a hét" and "nov. 30. – dec. 6." stand before November 30, and nothing stands before November 28

### Requirement: Past days that do not load can be asked for again

While past days load, the planner SHALL say so and the other days SHALL stay usable. When the load fails, it SHALL say "Nem sikerült betölteni a korábbi napokat." and offer "korábbi napok" again.

#### Scenario: No connection
- **WHEN** the user taps "korábbi napok" without a connection
- **THEN** the message is shown, the days stay, and a tap with a connection adds the past days

### Requirement: Reloading covers the past days shown

When the plan loads again, the past days shown SHALL load again too and SHALL stay on the screen. When any of it fails, all days SHALL stay as they were, with the message about the failed refresh.

#### Scenario: Recipe deleted
- **GIVEN** a past day shows "Gulyásleves"
- **WHEN** the user opens and deletes it
- **THEN** the planner shows the same days, and that day says "nem volt tervezve"
