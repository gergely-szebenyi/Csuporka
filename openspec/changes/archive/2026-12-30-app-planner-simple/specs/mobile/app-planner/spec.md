# Spec Delta

## MODIFIED Requirements

### Requirement: The planner shows seven days from today

The Tervező tab SHALL show seven days (Figma `23:248`), from the today that came with the plan to six days later, each with its weekday and date, whether or not it has a recipe. Nothing SHALL stand below the last day.

#### Scenario: Today is Saturday, December 5
- **GIVEN** the plan's today is Saturday, December 5
- **WHEN** the planner is shown
- **THEN** it lists the days from December 5 to December 11, and the title's date is "Szombat, december 5."

#### Scenario: Device clock a day ahead
- **GIVEN** the device's date is December 6 and the plan's today is December 5
- **WHEN** the planner is shown
- **THEN** December 5 is shown as today

### Requirement: The variety block tells which categories the week covers

Above the days the planner SHALL show the six categories with icon and name. Each SHALL be marked as covered when a recipe planned for the seven days has it, and as missing otherwise. The marks SHALL differ in shape, not only in color. While none of the shown days has a recipe, the planner SHALL show no categories.

#### Scenario: No rice this week
- **GIVEN** the planned recipes cover every category but Rizs
- **WHEN** the planner is shown
- **THEN** Rizs is marked as missing and the other five as covered

#### Scenario: Nothing planned yet
- **GIVEN** none of the seven days has a recipe and no past days are shown
- **WHEN** the planner is shown
- **THEN** the days stand right below the title, without categories

#### Scenario: Largest text
- **WHEN** the planner is shown on a phone with the largest text size
- **THEN** the categories stand in two rows, and every name can be read in full

### Requirement: Past days are added a week at a time

Beside the title the planner SHALL offer an icon button named "Korábbi napok" (Figma `23:248`) once the plan is there. Each tap SHALL add the seven days before the oldest shown day and bring them on the screen (Figma `25:402`), without a limit.

#### Scenario: First tap
- **GIVEN** today is Saturday, December 5
- **WHEN** the user taps the icon beside the title
- **THEN** the days from November 28 to December 4 are shown above today

#### Scenario: Second tap
- **GIVEN** the days from November 28 are shown
- **WHEN** the user taps the icon again
- **THEN** the days from November 21 are shown

#### Scenario: Tap after scrolling back
- **GIVEN** the days from November 28 are shown and the user scrolled down to today
- **WHEN** the user taps the icon
- **THEN** November 21 is the first day on the screen

#### Scenario: Before the first plan
- **WHEN** the first load runs or has failed
- **THEN** the title has no icon beside it

### Requirement: The header follows the days on the screen

The title, its date and the variety block SHALL describe the days on the screen. When the first one is a past day, the title SHALL be "Korábbi napok" with the dates of the seven days from it, and the variety SHALL be that of those seven days. Otherwise, and at the end of a scrolled list, they SHALL describe the seven days from today.

#### Scenario: Past days on the screen
- **WHEN** November 28 is the first day on the screen
- **THEN** the title is "Korábbi napok" with "nov. 28. – dec. 4.", and the variety counts the recipes of those days

#### Scenario: Empty past week
- **GIVEN** nothing was planned from November 14 to 20, and today has a recipe
- **WHEN** November 14 is the first day on the screen
- **THEN** the six categories are shown and none is marked as missing

#### Scenario: Back at today
- **WHEN** the user scrolls down until today is the first day on the screen
- **THEN** the title is "Ez a hét" again with today's date

#### Scenario: End of the list on a high screen
- **GIVEN** the screen is so high that a past day is still visible at the end of the list
- **WHEN** the user scrolls to the end
- **THEN** the title is "Ez a hét" with today's date

### Requirement: Past days that do not load can be asked for again

While past days load, a loading sign SHALL stand in the place of the icon button, and the other days SHALL stay usable. When the load fails, it SHALL say "Nem sikerült betölteni a korábbi napokat." below the title and offer the icon button again.

#### Scenario: No connection
- **WHEN** the user taps the icon without a connection
- **THEN** the message is shown, the days stay, and a tap with a connection adds the past days

### Requirement: The planner can be used with a screen reader

Each day SHALL be read as one element with its full date and its recipe, or "nincs recept". Each category SHALL be read with whether it is covered, missing or not planned yet. The icon beside the title SHALL be read by its name, and the loading of past days as "Betöltjük a korábbi napokat…".

#### Scenario: A planned day
- **WHEN** a screen reader reaches the row of Tuesday, December 8
- **THEN** it reads "Kedd, december 8." and the recipe's name, and offers to open it

#### Scenario: Missing category
- **WHEN** a screen reader reaches Rizs, which no planned recipe has
- **THEN** it reads "Rizs" and "hiányzik"

#### Scenario: Loading past days
- **WHEN** a screen reader user taps "Korábbi napok"
- **THEN** it says "Betöltjük a korábbi napokat…"
