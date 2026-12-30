# Decisions: app-profile-simple

Chunk: app-household-ui, app-notifications-ui
D1 and D2 follow the variants that the user chose on 2026-12-30 (Profil 4 and Értesítések 4 in `docs/design/simplify.html`) and their Figma screens. The others were chosen by the agent on 2026-12-30 at the user's standing request: no decision interview, the recommended options, to be corrected later if needed. Not yet reviewed by the user.

## Summary

The profile, the household screens and the notification screens keep their content and take the simplified spacing: everything stands 24 from both edges, and a row's icon stands where the text above it begins. Only the number of recipes leaves the profile. With this every screen is simplified, so the old spacing is removed from the code.

## Decisions

### D1: What the profile shows

- **Question**: What leaves the profile?
- **Decision**: Only the number of recipes in the row "Receptek". The picture, the address, the account type, the members, the invite and the icons of the rows stay.
- **Alternatives**: Three rows only, with the household and the settings behind them (variant 3).
- **Why**: Chosen by the user; Figma 6.1 and 6.2.
- **Depends on**: none

### D2: The notification settings

- **Question**: What changes on them?
- **Decision**: Only the spacing.
- **Alternatives**: The reminder and its time in one row, without icons (variant 3).
- **Why**: Chosen by the user; Figma 7.2.
- **Depends on**: none

### D3: The number of recipes while joining

- **Question**: The sheet that confirms joining says how many recipes move over. Does it stay?
- **Decision**: Yes. The profile goes on loading the recipes for it.
- **Alternatives**: Leaving the number out there too.
- **Why**: Figma 6.6 shows it, and joining cannot be undone.
- **Depends on**: D1

### D4: The right edge

- **Question**: Some texts ended 20 or 16 from the right edge. What now?
- **Decision**: 24 on both sides on every screen, for the shared titles, headings, notes and states too.
- **Alternatives**: Keeping the right side as it is.
- **Why**: Figma, on all three sizes.
- **Depends on**: none

## Facts

- Figma, looked at on 2026-12-30: 6.1 `31:248`, 6.2 `31:394`, 6.3 `31:571`, 6.4 `31:646`, 7.1 `33:248`, 7.2 `33:298`, 7.4 `33:515`; tablet 6.2 `63:3998`, 7.2 `64:1605`.
- Measures: a row is 54 high, its icon 22 at the edge, 12 between all its parts; the space above the parts is unchanged.
- Sheets (6.6, 7.3) and the scanner (6.5) already look as in Figma.
- The recipe picker shows the shared loading and empty states on a sheet, 22 from its edges.

## Out of scope

- The sign-in and the open tasks of `app-auth-ui` and `app-notifications-ui`, which wait for the user's accounts.

## Deferred

None
