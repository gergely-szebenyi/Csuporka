# Spec Delta

## ADDED Requirements

### Requirement: A wide shopping list has two columns

When the page is at least 560dp wide at the text scale, the shopping list SHALL show its groups in two columns that scroll together. The order SHALL go down the first column and then down the second, and a group SHALL NOT be split.

#### Scenario: Tablet
- **GIVEN** four planned recipes with five, one, four and four rows
- **WHEN** the shopping list tab is shown in a window 820dp wide
- **THEN** the first two are in the first column and the last two in the second

#### Scenario: Phone
- **WHEN** the shopping list is shown in a window 393dp wide
- **THEN** all groups are in one column

### Requirement: The list beside the planner only shows and marks

Beside the planner the shopping list SHALL have its title but neither the wordmark nor the button for a new item. Marking items SHALL work as on the tab.

#### Scenario: Mark beside the planner
- **WHEN** the user marks "Tejföl" beside the planner and opens the tab Bevásárlás
- **THEN** "Tejföl" is marked there too
