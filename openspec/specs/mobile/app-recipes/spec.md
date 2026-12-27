# app-recipes Specification

## Purpose

Defines how the app presents and checks a recipe: the Hungarian labels of the recipe categories and units, the order the categories appear in, and the check a recipe passes before the app sends it.

## Requirements

### Requirement: Categories have Hungarian labels
The app SHALL show each recipe category, whose keys `specs/contract/domain-recipe/spec.md`, requirement "Categories are a fixed set", defines, with this label: `VEGETABLE_STEW` Főzelék, `MEAT` Hús, `FISH` Hal, `RICE` Rizs, `POTATO` Krumpli, `PASTA` Tészta. The labels are the ones the Figma recipe form (node `28:889`) and the planner's variety block (node `23:311`) show.

#### Scenario: Every category has its label
- **WHEN** the app shows each of the six categories
- **THEN** it shows Főzelék, Hús, Hal, Rizs, Krumpli and Tészta, and no category shows its key

### Requirement: Units have Hungarian labels
The app SHALL show each unit of an ingredient line with the label that `specs/contract/domain-recipe/spec.md`, requirement "Ingredient lines", gives for its key: g, dkg, kg, ml, dl, l, db, ek, tk, kk, csipet.

#### Scenario: Every unit has its label
- **WHEN** the app shows each of the eleven units
- **THEN** it shows g, dkg, kg, ml, dl, l, db, ek, tk, kk and csipet, and no unit shows its key

#### Scenario: Pinch
- **WHEN** the app shows an ingredient line with the unit `PINCH`
- **THEN** the unit reads csipet

### Requirement: Categories appear in a fixed order
Wherever the app lists categories, it SHALL list them in the order Főzelék, Hús, Hal, Rizs, Krumpli, Tészta, whatever order they were chosen in. A recipe the app sends SHALL carry its categories in the same order.

#### Scenario: Categories chosen in another order
- **WHEN** a recipe gets the categories Tészta and then Főzelék
- **THEN** the app lists them as Főzelék, Tészta, and the request it sends lists `VEGETABLE_STEW` before `PASTA`

### Requirement: A recipe holds each category once
A recipe in the app SHALL hold each category at most once. Choosing a category the recipe already has SHALL leave it with one copy, so the app never sends a repeated category.

#### Scenario: Category chosen twice
- **WHEN** a recipe gets the category Hús twice
- **THEN** it has Hús once, and its check reports no `DUPLICATE` field error

### Requirement: The app's recipe check gives the backend's field errors
The app SHALL check a recipe with the contract's validator, as `specs/contract/contract-validation/spec.md`, requirement "Both sides check requests with the contract's validators", requires. A failed check SHALL give the same field errors, with the same paths, codes, limits and order, as a 400 `VALIDATION_FAILED` response for that recipe, in the same form as the app holds that response's errors.

#### Scenario: Errors in several fields
- **WHEN** the app checks a recipe with the name `""` and 51 ingredient lines, of which the third has an empty name
- **THEN** the check fails with, in this order: the name `REQUIRED`, the ingredient list `TOO_MANY` with the maximum 50, the third line's name `REQUIRED`

#### Scenario: Recipe at every limit
- **WHEN** the app checks a recipe with a name of 100 characters, a description of 5000 characters, 50 ingredient lines each with a quantity of 20 and a name of 100 characters, and all six categories
- **THEN** the check succeeds

#### Scenario: Name over the limit
- **WHEN** the app checks a recipe whose name has 101 characters
- **THEN** the check fails with one field error for the name with the code `TOO_LONG` and the maximum 100
