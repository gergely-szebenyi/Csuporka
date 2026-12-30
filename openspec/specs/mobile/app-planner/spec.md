# mobile/app-planner Specification

## Purpose

Defines what the planner shows for each day of the coming week, how it tells which recipe categories the week covers, and how the plan is loaded and refreshed.

## Requirements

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

### Requirement: Today stands out

Today SHALL be the first day. Its row SHALL look like the other days' rows, but it SHALL be marked "ma" instead of the weekday and be shown in the brand color, with the planned recipe, or "Recept hozzáadása" when it has none.

#### Scenario: Today has a recipe
- **WHEN** "Lencsefőzelék fasírttal" is planned for today
- **THEN** today's row shows "ma" and "Lencsefőzelék fasírttal" in the brand color

#### Scenario: Today is empty
- **WHEN** nothing is planned for today
- **THEN** today's row shows "ma" and "Recept hozzáadása"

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

While past days load, a loading sign SHALL stand in the place of the icon button, and the other days SHALL stay usable. When the load fails, it SHALL say "Nem sikerült betölteni a korábbi napokat." below the title and offer the icon button again.

#### Scenario: No connection
- **WHEN** the user taps the icon without a connection
- **THEN** the message is shown, the days stay, and a tap with a connection adds the past days

### Requirement: Reloading covers the past days shown

When the plan loads again, the past days shown SHALL load again too and SHALL stay on the screen. When any of it fails, all days SHALL stay as they were, with the message about the failed refresh.

#### Scenario: Recipe deleted
- **GIVEN** a past day shows "Gulyásleves"
- **WHEN** the user opens and deletes it
- **THEN** the planner shows the same days, and that day says "nem volt tervezve"
