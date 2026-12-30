# Spec Delta

## MODIFIED Requirements

### Requirement: Categories have Hungarian labels
The app SHALL show each recipe category, whose keys `specs/contract/domain-recipe/spec.md`, requirement "Categories are a fixed set", defines, with this label: `VEGETABLE_STEW` Főzelék, `MEAT` Hús, `FISH` Hal, `RICE` Rizs, `POTATO` Krumpli, `PASTA` Tészta. The labels are the ones Figma shows in the recipe collection (`28:248`) and on the planner (`23:248`).

#### Scenario: Every category has its label
- **WHEN** the app shows each of the six categories
- **THEN** it shows Főzelék, Hús, Hal, Rizs, Krumpli and Tészta, and no category shows its key
