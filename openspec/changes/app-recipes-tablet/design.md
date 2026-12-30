# Design

## Context

Phones navigate with routes: `RecipeDetailRoute` and `NotificationSettingsRoute` cover the screen that opened them. That stays.

## Goals / Non-Goals

**Goals:**
- Phones behave exactly as before.
- One mechanism for the three pairs.

**Non-Goals:**
- Material's adaptive library: a new dependency, with its own look and back behavior, for three pairs of screens.

## Decisions

### Panes (D2, D3)

- `AppPanes(first, second)` in the design system places one or two panes, with the dashed line between them. `hasRoomForPanes(width, fontScale)` is a pure function; `AppNavigation` measures the room beside the rail and hands the answer down as a `CompositionLocal`, so a screen inside a pane does not measure itself.
- The first pane is the same composition with and without a second one, so its scroll position survives.

### What is open (D4-D6)

- In a wide window, what is open is kept in the `savedStateHandle` of the entry of the first screen (the recipe's ID, or a flag for the notifications), as `leaveInvite` does. It survives leaving the tab and the process.
- When the window gets narrow, the first screen's destination takes the value out and navigates to the route. When it gets wide, the route's destination puts the value into the entry below it and leaves. So on a phone nothing ever reads the handle.
- `DetailPanes` in the new package `.panes` does this for all pairs. The detail's ViewModel lives in a `ViewModelStore` of its own, one per open recipe, which is cleared when the pane closes or shows another one.

### Two columns (D9)

- A pure function shares the groups by their row counts. The two columns are one `LazyColumn` item: a list is at most a week of recipes and 100 manual items, so it need not be lazy when it is wide.

## Risks / Trade-offs

- [A short flicker when a tablet is rotated, because a route opens or closes] → Accepted; the screen changes its layout at that moment anyway.
- [The wide shopping list composes all rows] → Bounded by the limits of the list.
