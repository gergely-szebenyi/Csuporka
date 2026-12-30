# Design

## Context

The shared components start 78 from the left by default, and the simplified screens pass 24 as `startInset`. `AppListRow` draws its icon in the old margin.

## Goals / Non-Goals

**Goals:**
- One spacing in the code, so that a new screen gets it without asking for it.

**Non-Goals:**
- New components or new states.

## Decisions

### Shared components (D4)

- `AppPageTitle`, `AppSectionHeader`, `AppEndNote` and `AppListRow` stand `pageEdge` from both edges and have no parameter for it.
- `AppEmptyState`, `AppLoadFailed` and `AppLoading` have `inset`, `pageEdge` by default and used on both sides, because the recipe picker shows them on a sheet.
- `contentInset`, `marginColumn` and `screenEdge` leave `CsuporkaLayout` when nothing uses them.

### Profile (D1, D3)

- `ProfileContent.recipeCount` stays for `JoinSheet`. Only the row stops showing it.

## Risks / Trade-offs

- [The right side of every screen changes by 4] → The UI tests of all screens run, and the changed screens are compared with Figma.
