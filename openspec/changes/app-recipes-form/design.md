# Design

## Context

`app-recipes-ui` added the package `.recipes` with its repository, two screens and the pattern for features. This change adds a third screen. Behavior and texts are in `specs/mobile/app-recipe-form`.

## Goals / Non-Goals

**Goals:**
- `app-recipes-connect` still replaces only the repository.
- The contract's validator is the only place with field rules, besides the missing unit.

**Non-Goals:**
- A general form framework.

## Decisions

### Files (D13)

```
.recipes   RecipeFormFields.kt      the typed content and its rules, no UI
           RecipeFormViewModel.kt   State, Action, Event
           RecipeFormScreen.kt      Root and Screen
           IngredientRow.kt         header, row, input cell
           ChoiceTile.kt            Category Option; also the unit tiles
           UnitSheet.kt
```

### Repository

`createRecipe(draft): EmptyResult<DataError>` and `updateRecipe(id, draft): EmptyResult<DataError>`. The in-memory one inserts a new recipe in Hungarian order: by the alphabet of `recipeLetter`, then by the folded name. That is close enough to the backend's collation for sample data.

### Fields (D4, D6, D11, D12)

`RecipeFormFields` holds a `TextFieldState` for the name and the description, a snapshot list of lines (each with a stable key, two `TextFieldState`s and a unit) and the chosen categories. It is created in the ViewModel, from nothing or from a `Recipe`.

- `content()` is the trimmed content without empty lines. Two contents are equal when nothing changed (D7).
- `problems()` runs `RecipeDraft.validate()` and maps the paths back to fields. Incomplete lines are found first, because a missing unit cannot be put in a draft; only the complete lines go through the validator, and their indexes are mapped back.
- The screen calls `problems()` during composition once the first save was tried, so the errors follow the typing without a flow of texts through the ViewModel.

### ViewModel (D3, D9, D10)

`RecipeFormState(fields: RecipeFormFields?, loadError, showsProblems, isSaving, saveError, isDiscardDialogOpen)`. `fields` is null until an edited recipe has loaded. Events: `Closed` and `ShowProblem`, which carries the first problem; the screen moves the focus there.

### Details reload (D8)

`RecipeDetailViewModel` loads on `OnShow` instead of in `init`, like the list. With a recipe on the screen, a failed reload changes nothing, except `NotFound`, which replaces the recipe.

### Navigation (D2)

`RecipeFormRoute(recipeId: String? = null)` in the Profil graph. `AppNavigation` hides the bar and the rail when the current destination is a task route, and pads the screens on all four edges then. The back handler is `NavigationBackHandler`, enabled only while the form has changes, so an unchanged form keeps the system's back animation.

## Risks / Trade-offs

- [The bar disappears at once while the screens cross-fade] → Accepted; no transition is designed.
- [`TextFieldState` in the ViewModel ties it to Compose Foundation] → It has no UI and works in host tests.
- [Text lost when Android stops the app] → D12.
