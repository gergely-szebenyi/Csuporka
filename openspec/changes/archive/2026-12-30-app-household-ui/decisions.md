# Decisions: app-household-ui

Chunk: app-household-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** The user had approved D5's libraries before, on the same day. Chosen by the agent at the user's request: no decision interview, the recommended options, to be corrected later if needed.

## Summary

The Profil tab shows the user and their household. A user on their own can create a shared household or join one by scanning its QR code; a member can show that code. The account can be deleted.

## Decisions

### D1: One change

- **Question**: Is the chunk split?
- **Decision**: No.
- **Alternatives**: Splitting off the scanning.
- **Why**: The user asked for bigger steps on 2026-12-30.
- **Depends on**: none

### D2: The rows "Értesítések" and "Kijelentkezés"

- **Question**: Figma 6.1 has them. Are they built now?
- **Decision**: No. Each comes with the chunk that gives it something to do: `app-notifications-ui` and `app-auth-ui`.
- **Alternatives**: Rows that do nothing.
- **Why**: A row that does nothing looks broken.
- **Depends on**: none

### D3: A missing name or email address

- **Question**: Both can be `null`. What stands there?
- **Decision**: Without a name "Névtelen felhasználó"; without an address its line is left out. The avatar holds the first letters of the first and last word of the name, else the first letter of the address, else "?". Under a member's avatar stands the last word of the name, as in Figma.
- **Alternatives**: Hiding the card.
- **Why**: Apple may give neither. The last word is the first name in Hungarian order only; a name in English order shows the family name.
- **Depends on**: none

### D4: Creating a household

- **Question**: What is asked, and what happens then?
- **Decision**: One field, 1-50 characters after trimming. After "Létrehozás" the profile shows the new household.
- **Alternatives**: Going on to the invite.
- **Why**: Figma 6.3, `domain-household`.
- **Depends on**: none

### D5: Libraries for QR codes

- **Question**: What draws and what reads the code?
- **Decision**: QRose draws it. On Android CameraX and ML Kit (the bundled model, which needs no download) read it, on iOS AVFoundation, which is part of the system.
- **Alternatives**: KScan or another shared scanner; writing the drawing ourselves.
- **Why**: The camera parts come from Google and Apple, so they are maintained. A shared scanner is one person's project.
- **Depends on**: none

### D6: What the code holds

- **Question**: What is in the QR code, and how long does it live?
- **Decision**: `csuporka://invite/` and the invite code the backend gives. It does not expire and can be used by several people.
- **Alternatives**: The bare code; a code for one use.
- **Why**: The prefix tells an invite from any other QR code. `design.html` 6.4 and 6.5 decided that it does not expire.
- **Depends on**: none

### D7: Scanning

- **Question**: What happens with the camera permission and with a wrong code?
- **Decision**: The system asks when the scanner opens. Without the permission the screen says why it is needed, and a button opens the phone's settings. A QR code that is not an invite, or an invite that does not exist, gives a message and the camera goes on.
- **Alternatives**: A screen of our own before the system's question.
- **Why**: The user has just tapped "Csatlakozás QR-kóddal", so the question explains itself.
- **Depends on**: D6

### D8: Confirming the join

- **Question**: What does the user see before joining?
- **Decision**: Figma 6.6 over the profile: the members, what moves over, that the other household's recipe stays on a day that both planned, and that there is no leaving. Without recipes the sentence does not count them.
- **Alternatives**: none
- **Why**: Figma 6.6. It settles the open question on merge conflicts.
- **Depends on**: none

### D9: Who can join

- **Question**: Figma 6.7 has a row "Csatlakozás másik háztartáshoz" for a member of a shared household. Is it built?
- **Decision**: No.
- **Alternatives**: Building it.
- **Why**: The breakdown decided on 2026-12-06 that only a user on their own can join; the frame is older.
- **Depends on**: none

### D10: Deleting the account

- **Question**: What does the confirmation say, and what follows?
- **Decision**: Figma's text in a shared household. For a user on their own: "A fiókod, a recepteid, a terved és a bevásárlólistád végleg törlődik." If it fails, a toast says so. Afterwards the app has to show the sign-in, which `app-auth-ui` adds; until then it goes to the Tervező tab.
- **Alternatives**: One text for both.
- **Why**: With the last member the household's data goes too (`domain-household`).
- **Depends on**: none

### D11: Tablet

- **Question**: What does a wide window show?
- **Decision**: The phone layout, at most 600 wide.
- **Alternatives**: Two columns now.
- **Why**: Tablet layouts come at the end of wave 3, `app-recipes-tablet`.
- **Depends on**: none

## Facts

- Figma: 6.1 `31:248`, 6.2 `31:394`, 6.3 `31:571`, 6.4 `31:646`, 6.5 `31:910`, 6.6 `31:938`, 6.7 `31:1130`, read on 2026-12-30.
- Neither the emulator nor the iOS simulator can show a QR code to its camera without preparation, so reading a real code has to be tried on a phone.

## Out of scope

- The real data source: `app-household-connect`.

## Deferred

None
