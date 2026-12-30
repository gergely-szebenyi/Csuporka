# Spec Delta

## Purpose

Defines what the planner shows for each day of the coming week, how it tells which recipe categories the week covers, and how the plan is loaded and refreshed.

## ADDED Requirements

### Requirement: The planner shows seven days from today

The Tervező tab SHALL show seven days (Figma `23:248`), from the today that came with the plan to six days later, each with its weekday and date, whether or not it has a recipe. Below the last day it SHALL say "egy hétre előre lehet tervezni".

#### Scenario: Today is Saturday, December 5
- **GIVEN** the plan's today is Saturday, December 5
- **WHEN** the planner is shown
- **THEN** it lists the days from December 5 to December 11, and the title's date is "Szombat, december 5."

#### Scenario: Device clock a day ahead
- **GIVEN** the device's date is December 6 and the plan's today is December 5
- **WHEN** the planner is shown
- **THEN** December 5 is shown as today

### Requirement: Today stands out

Today SHALL be the first day and SHALL be shown on a sticky note with the text "mai ebéd" and the planned recipe, or "Recept hozzáadása" when it has none.

#### Scenario: Today has a recipe
- **WHEN** "Lencsefőzelék fasírttal" is planned for today
- **THEN** the note shows "mai ebéd" and "Lencsefőzelék fasírttal"

#### Scenario: Today is empty
- **WHEN** nothing is planned for today
- **THEN** the note shows "mai ebéd" and "Recept hozzáadása"

### Requirement: A day shows its recipe or that it is empty

Each day after today SHALL show its recipe's name, or "Recept hozzáadása" when it has none. A day whose recipe is the same as the day before SHALL be shown muted, as the continuation of that day.

#### Scenario: One recipe on two days
- **GIVEN** "Rántott hal krumplipürével" is planned for Sunday and Monday, and another recipe for Saturday
- **WHEN** the planner is shown
- **THEN** both days show the name, and only Monday is muted

#### Scenario: Same recipe with a day between
- **GIVEN** the same recipe is planned for Monday and Wednesday, and nothing for Tuesday
- **WHEN** the planner is shown
- **THEN** neither day is muted

### Requirement: The next week is separated

Between a Sunday and the Monday after it the planner SHALL show "Jövő hét" with the dates of that week from Monday to Sunday.

#### Scenario: Within one month
- **WHEN** the plan's today is Saturday, December 5
- **THEN** "Jövő hét" and "dec. 7–13." stand between December 6 and 7

#### Scenario: Across two months
- **WHEN** the next week lasts from December 28 to January 3
- **THEN** its dates read "dec. 28. – jan. 3."

#### Scenario: Today is Monday
- **WHEN** the plan's today is a Monday
- **THEN** no week is separated

### Requirement: The variety block tells which categories the week covers

Above the days the planner SHALL list the six categories. Each SHALL be marked as covered when a recipe planned for the seven days has it, and as missing otherwise. The marks SHALL differ in shape, not only in color.

#### Scenario: No rice this week
- **GIVEN** the planned recipes cover every category but Rizs
- **WHEN** the planner is shown
- **THEN** Rizs is marked as missing and the other five as covered

#### Scenario: Nothing planned yet
- **GIVEN** none of the seven days has a recipe
- **WHEN** the planner is shown
- **THEN** all six categories have an empty box and none is marked as missing

### Requirement: A planned day opens its recipe

A tap on a day with a recipe SHALL open the recipe's details inside the Tervező tab. Going back, or deleting the recipe there, SHALL return to the planner.

#### Scenario: Open and return
- **GIVEN** "Rakott krumpli" is planned for Thursday
- **WHEN** the user taps Thursday and then goes back
- **THEN** the details of "Rakott krumpli" are shown with Tervező still selected, and then the planner

#### Scenario: Empty day
- **WHEN** the user taps a day without a recipe
- **THEN** nothing happens

### Requirement: The plan is loaded each time the planner appears

The planner SHALL load the plan each time it appears, and SHALL keep showing the earlier plan meanwhile. Before the first plan arrives it SHALL show the loading state "Betöltjük a hetet…" under the title, without a date.

#### Scenario: First opening
- **WHEN** the app starts and the plan has not arrived yet
- **THEN** the title "Ez a hét" without a date and "Betöltjük a hetet…" are shown

#### Scenario: Coming back from another tab
- **GIVEN** the plan was shown earlier
- **WHEN** the user returns to the Tervező tab
- **THEN** the earlier plan is visible at once and the plan is loaded again

### Requirement: A failed first load can be retried

When the first load fails, the planner SHALL say "Most nem érjük el a heti tervet", name the reason, and offer "Újrapróbálás", which SHALL load the plan again.

#### Scenario: No connection, then retry
- **GIVEN** the first load failed because there is no connection
- **WHEN** the connection is back and the user taps "Újrapróbálás"
- **THEN** the seven days are shown

### Requirement: Pulling down reloads the plan

Pulling the planner down SHALL load the plan again. When a reload fails, the earlier plan SHALL stay with a message that it may be out of date, until a reload succeeds.

#### Scenario: Another member changed the plan
- **GIVEN** another household member planned a recipe for Wednesday
- **WHEN** the user pulls the planner down
- **THEN** Wednesday shows that recipe

#### Scenario: Failed refresh
- **WHEN** the user pulls the planner down and the load fails
- **THEN** the seven days stay, with the message above them

### Requirement: The planner can be used with a screen reader

Each day SHALL be read as one element with its full date and its recipe, or "nincs recept". Each category SHALL be read with whether it is covered, missing or not planned yet.

#### Scenario: A planned day
- **WHEN** a screen reader reaches the row of Tuesday, December 8
- **THEN** it reads "Kedd, december 8." and the recipe's name, and offers to open it

#### Scenario: Missing category
- **WHEN** a screen reader reaches Rizs, which no planned recipe has
- **THEN** it reads "Rizs" and "hiányzik"
