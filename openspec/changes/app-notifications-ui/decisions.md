# Decisions: app-notifications-ui

Chunk: app-notifications-ui
**Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.** Chosen by the agent at the user's request: no decision interview, the recommended options, to be corrected later if needed.

## Summary

After the first sign-in the app explains the daily reminder and asks for the permission. On the profile the user turns the reminder on or off and chooses its time. The app can receive push messages, and a tap on one opens the planner.

## Decisions

### D1: One change

- **Question**: Is the chunk split?
- **Decision**: No.
- **Alternatives**: Splitting off the push part.
- **Why**: The user asked for bigger steps on 2026-12-30.
- **Depends on**: none

### D2: When the app asks

- **Question**: When does Figma 7.1 appear?
- **Decision**: Once per device, after the first sign-in, before the system's own window. It does not appear when the system has nothing to ask: on Android 12 and older, or when the user has already answered.
- **Alternatives**: At every start until the user agrees.
- **Why**: Figma 7.1's note. Asking again would annoy, and the profile has the switch.
- **Depends on**: none

### D3: "Most nem" and a refusal

- **Question**: What follows from each answer?
- **Decision**: "Most nem" turns the reminder off without the system's window. After a refusal in the system's window the reminder stays on in the settings and Figma 7.4 says that the phone blocks it.
- **Alternatives**: Treating both the same.
- **Why**: After "Most nem" the system can still be asked later; after a refusal only the phone's settings help.
- **Depends on**: D2

### D4: Turning the reminder on later

- **Question**: What does the switch do without the permission?
- **Decision**: It asks through the system's window if that is still possible; otherwise Figma 7.4 shows, with the way to the phone's settings.
- **Alternatives**: none
- **Why**: Figma 7.4.
- **Depends on**: D3

### D5: The settings

- **Question**: What can be set, and what are the defaults?
- **Decision**: On, at 10:00, every day. The time is chosen in steps of 5 minutes and saved with "Mentés". The switch reacts at once and goes back with a toast if saving fails.
- **Alternatives**: Steps of one minute; the system's own time picker.
- **Why**: Figma 7.2 and 7.3. The switch follows the shopping list's pattern.
- **Depends on**: none

### D6: Where it is

- **Question**: Where do the settings live?
- **Decision**: Behind the row "Értesítések" on the profile, under "Receptek". The row shows the time, or "Kikapcsolva".
- **Alternatives**: A separate settings screen.
- **Why**: Figma 6.1 and 7.2. The word for the off state is not in Figma.
- **Depends on**: none

### D7: Libraries

- **Question**: What receives the messages?
- **Decision**: Firebase Cloud Messaging: its Android library, and its Swift package on iOS.
- **Alternatives**: A shared wrapper such as KMPNotifier.
- **Why**: The breakdown decided on FCM. The wrapper is one person's project. The device is known by its Firebase installation ID: Firebase deprecated the older registration token in 2026.
- **Depends on**: none

### D8: Building without the Firebase files

- **Question**: The Firebase project does not exist yet, and its files are never committed. How does the app build?
- **Decision**: Without the files the app builds and runs, but is not registered and gets no messages.
- **Alternatives**: Placeholder files in the repository.
- **Why**: CI and a fresh checkout must build.
- **Depends on**: D7

### D9: A message while the app is open

- **Question**: Is it shown?
- **Decision**: No.
- **Alternatives**: Showing it as a toast.
- **Why**: The planner shows the empty days anyway.
- **Depends on**: none

### D10: Tap on a message

- **Question**: What opens?
- **Decision**: The Tervező tab's first screen, whatever was open. Without a session the sign-in comes first.
- **Alternatives**: Opening the empty day.
- **Why**: Figma 7.5's note.
- **Depends on**: none

### D11: Tablet

- **Question**: What does a wide window show?
- **Decision**: The phone layout, at most 600 wide.
- **Alternatives**: Figma's two columns now.
- **Why**: Tablet layouts come at the end of wave 3.
- **Depends on**: none

### D12: Trying iOS later

- **Question**: Push messages on iOS need a paid Apple Developer membership. Does this change wait for it?
- **Decision**: No. The test message is tried only on Android now. The user decided it on 2026-12-30: no payment before the app is to be released for the iPhone.
- **Alternatives**: Buying the membership now.
- **Why**: Android needs only the free Firebase project. The code for iOS is ready, and without its Firebase file the app only gets no messages (D8).
- **Depends on**: D8

## Facts

- Texts and states: the Figma page 7, screens 7.1-7.5. The frames have to be read before the screens are built.
- The app stores nothing on the device yet. D2 needs one flag: a file that is not backed up on Android, `NSUserDefaults` on iOS, without a library.
- `POST_NOTIFICATIONS` is asked for from Android 13 (API 33); the app's minimum is API 28.

## Out of scope

- Sending the installation ID and the settings to the backend: `app-notifications-connect`.
- Deciding when a reminder is due, and its text: `be-notifications`.

## Deferred

- The Firebase project and its Android file: the user sets them up before the last task, the test message.
- The Apple Developer membership, the APNs key, the iOS file and the first message on an iPhone: before the first release for the iPhone (D12).
