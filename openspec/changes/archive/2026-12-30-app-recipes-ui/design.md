# Design

## Context

This is the app's first feature. `.domain.recipe` has `Recipe`, `RecipeSummary`, `RecipeId` and the labels; `.designsystem` has every shared component the two screens need, except a page frame. There is no ViewModel, repository or feature module in Koin yet, and `AppNavigation` shows placeholders. Texts and behavior are in `specs/mobile/app-recipe-collection`; the Figma nodes are in `decisions.md`, "Facts".

## Goals / Non-Goals

**Goals:**
- `app-recipes-connect` replaces one class and one Koin line, and touches no screen.
- `app-recipes-form` adds its buttons and routes without changing the ViewModels' shape.

**Non-Goals:**
- General helpers for loading states or error texts. The second feature shows what is really shared.

## Decisions

### Files (D13)

```
.recipes                 RecipeRepository.kt, InMemoryRecipeRepository.kt, SampleRecipes.kt,
                         RecipesModule.kt, RecipesNavigation.kt
                         RecipeListScreen.kt, RecipeListViewModel.kt (with State and Action)
                         RecipeDetailScreen.kt, RecipeDetailViewModel.kt (with State, Action, Event)
                         RecipeRow.kt, LinkCard.kt, RecipeLoadFailed.kt (failed state of both screens)
                         RecipeSearch.kt, RecipeLetter.kt, DescriptionLinks.kt   (pure functions)
.domain.recipe           RecipeIcons.kt: Category.icon, next to Category.label
.designsystem.component  AppPage.kt
```

Everything is `internal`, except what `.app` already needs public (`profileGraph`).

### Repository (D2, D14)

```kotlin
internal interface RecipeRepository {
    suspend fun getRecipes(): Result<List<RecipeSummary>, DataError>
    suspend fun getRecipe(id: RecipeId): Result<Recipe, DataError>
    suspend fun deleteRecipe(id: RecipeId): EmptyResult<DataError>
}
```

`InMemoryRecipeRepository` starts from `SampleRecipes`, written in Hungarian order with fixed IDs, so it needs no sorting. A missing ID gives `NotFound`. Its KDoc says that `app-recipes-connect` deletes both files. The sample names and descriptions stand for what a household typed in, so they are Kotlin constants, not string resources.

`recipesModule` binds the repository as a `single` and both ViewModels, and joins `appModules`.

### State (D8, D9)

```kotlin
data class RecipeListState(
    val recipes: List<RecipeSummary>? = null,   // null: nothing loaded yet
    val isRefreshing: Boolean = false,          // only for pulling down
    val error: DataError? = null,               // of the last load
)
```

| `recipes` | `error` | Screen |
|---|---|---|
| null | null | loading |
| null | set | failed, with "Újrapróbálás" |
| empty | any | empty |
| not empty | null | list |
| not empty | set | list with the note above it |

`RecipeListRoot` sends `OnShow` from a `LaunchedEffect(Unit)`. It runs again each time the screen enters the composition, which covers coming back from a recipe and from another tab. The ViewModel does not load in `init`, so opening the screen loads once. A new load cancels the one still running.

`RecipeDetailState` holds the recipe, the load error, whether the dialog is open, whether a delete runs and whether it failed. `RecipeDetailViewModel` loads in `init`. Its only event is `Deleted`, sent after a successful delete and after `NotFound`.

The screens turn a `DataError` into a text with one `when`: `NoConnection` and `Timeout` are the connection, everything else is the general text.

### Search and letters (D6, D7)

The search text is a `rememberTextFieldState()` in the list screen, because `AppSearchField` edits a `TextFieldState`. It survives opening a recipe, switching tabs and rotation. The screen filters with `searchRecipes(recipes, query)`; the ViewModel does not know about it. The function lowercases both sides and replaces the nine accented Hungarian vowels.

`recipeLetter(name)` returns the letter; a row shows it when it differs from the row above. Lazy list keys are the ID as a string, because Android can save only simple keys.

### Links (D10)

`parseDescription(text): ParsedDescription` returns the text to show, the ranges of the links in it, and the distinct links with their display text and address. It walks the words of each line; a word that contains `http://` or `https://` counts from there on. A closing bracket is cut only when the link has no opening one. Only `http` and `https` addresses can come out of it.

Links in the text are `LinkAnnotation`s. Both they and the card's button open the address with `LocalUriHandler`, so no platform code is needed. The card shows the address without its scheme.

### Navigation (D3)

`RecipeListRoute` and `RecipeDetailRoute(recipeId: String)` are `@Serializable` and are added by `recipesScreens(navController)` inside the Profil graph, so the tab stays selected and keeps its place.

- `profileGraph` gets an `onOpenRecipes` callback for the placeholder's row. `AppNavigation` passes it, and passes `recipesScreens` through the existing `extraDestinations` parameter, whose KDoc no longer says "only tests".
- The detail ViewModel gets its `RecipeId` as a Koin parameter, not from `SavedStateHandle`, so its unit tests also run on the Android host.
- Opening uses `launchSingleTop`, so a double tap does not open a recipe twice. After a delete, the app pops back to `RecipeListRoute`, wherever the event arrives.

### Page frame (D12, D13)

`AppPage(topBar, content)` draws the top bar, the margin line from the title down, and the content over it, at most 600 wide and centred. The top bar and the line stay in place while the content scrolls. It draws no background and adds no insets, because `App()` and `AppNavigation` already do.

### Tests (D15)

- `FakeRecipeRepository` in `commonTest`: its results can be set, and a call can be held back to observe the loading states.
- `commonTest` unit tests: `RecipeListViewModelTest`, `RecipeDetailViewModelTest`, `InMemoryRecipeRepositoryTest`, `RecipeSearchTest`, `RecipeLetterTest`, `DescriptionLinksTest`. The ViewModel tests set the main dispatcher with `Dispatchers.setMain`.
- `RecipeListScreenUiTest` and `RecipeDetailScreenUiTest` give the screens a state, without a ViewModel. A fake `UriHandler` records the opened addresses.
- `RecipesNavigationUiTest` starts Koin with `appModules`, walks from the Profil tab to a recipe, deletes it and goes back.
- `KoinModulesTest` also resolves the repository and both ViewModels.

## Risks / Trade-offs

- [`koin-compose-viewmodel` may bring a lifecycle version that differs from the app's] → Task 1.1 compiles both platforms first. If it fails, stop and ask.
- [The design documents may differ from Figma] → Each screen task reads its Figma nodes first and reports differences.
- [Android throws when no app can open a web address] → The exception is caught and nothing happens. A phone without a browser is not worth a message.
- [Sample recipes could reach a real build] → No release exists before `infra-vps`, and `app-recipes-connect` comes earlier. The chunk file of `app-recipes-connect` lists the removal.
- [Leaving the details during a delete cancels the call] → Accepted; the list reloads and shows what really happened.
