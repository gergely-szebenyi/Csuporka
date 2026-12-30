# Decisions: be-profile

Chunk: be-auth
Chosen by the agent on 2026-12-29 at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed. Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.

## Summary

The Profile screen shows the user's name, email address and sign-in provider. This change stores the name and email at sign-in and adds the endpoint that returns the three. Google puts the name into its token; Apple gives it only to the app, so the sign-in request gets a name field.

## Decisions

### D1: Scope

- **Question**: What does the profile endpoint return?
- **Decision**: The signed-in user's name, email and provider. Read only. The household and its members come from `be-households`, on their own endpoint.
- **Alternatives**: one endpoint that also returns the household.
- **Why**: chosen by the agent at the user's request. It is what the top card of design 6.1 shows, and the household part has no backend yet.
- **Depends on**: none

### D2: Storing name and email

- **Question**: Are the name and email stored, although `backend-identity` forbids it today?
- **Decision**: Yes, on the user's row, both optional. Nothing else from the token is stored: no picture, no "verified" flag.
- **Alternatives**: the app keeps them on the phone.
- **Why**: chosen by the agent at the user's request. Household members must see each other's names (design 6.2), and Apple gives the name only once, so a new phone could never show it.
- **Depends on**: D1

### D3: Where the name and email come from

- **Question**: Which source is used for each provider?
- **Decision**: The email from the checked ID token, for both. The name from the token for Google, and from the new field of the sign-in request for Apple. A name sent with a Google sign-in is ignored.
- **Alternatives**: the app always sends both.
- **Why**: chosen by the agent at the user's request. The token is signed, the request field is not; the field is used only where there is no other source, and only for display.
- **Depends on**: D2

### D4: The sign-in request's name

- **Question**: What does the contract gain for Apple's name?
- **Decision**: `SignInRequestDto` gets `name: String?`: the name Apple gave the app at this sign-in, otherwise `null`. It must be present, like every contract field, so this is a breaking change. The validator does not check it.
- **Alternatives**: a separate endpoint for setting the name.
- **Why**: chosen by the agent at the user's request. Nothing calls sign-in yet, so breaking it costs nothing now.
- **Depends on**: D3

### D5: Later sign-ins

- **Question**: What happens to the stored values when the user signs in again?
- **Decision**: A value that arrives replaces the stored one; a missing or blank one leaves it. A token refresh changes nothing.
- **Alternatives**: keep the first values forever.
- **Why**: chosen by the agent at the user's request. A changed Google name is followed, and Apple's name, given once, is not lost.
- **Depends on**: D3

### D6: Missing values and hidden email

- **Question**: What if there is no name or email, or Apple hides the email?
- **Decision**: The endpoint returns `null` for a missing value. Apple's relay address is stored and returned like any other address.
- **Alternatives**: a made-up name; marking relay addresses.
- **Why**: chosen by the agent at the user's request. What to show instead of `null` is a matter for the screen.
- **Depends on**: D2

### D7: Unusual names

- **Question**: What if the name is too long or holds characters that cannot be stored?
- **Decision**: Control characters are removed, spaces at both ends are cut, and the name is shortened to 100 characters without splitting a character pair such as an emoji. The email gets the first two steps, no limit.
- **Alternatives**: 400 `VALIDATION_FAILED`.
- **Why**: chosen by the agent at the user's request. Nobody should be kept out of the app because of a name they did not type here.
- **Depends on**: D4

### D8: Path and types

- **Question**: What are the endpoint and its type called?
- **Decision**: `GET /api/profile`, 200, `ProfileDto(name, email, provider)`, in a new contract area `.profile` with `ProfilePaths`. The backend part is in `:identity`.
- **Alternatives**: `/api/users/me`; putting it into `.auth`.
- **Why**: chosen by the agent at the user's request, following `contract/AGENTS.md` §4
- **Depends on**: D1

### D9: Sign-in and joining a household at the same time

- **Question**: What keeps a sign-in from undoing a household change that happens at that moment?
- **Decision**: Sign-in updates only the name and email columns, and a household change only the household column.
- **Alternatives**: locking the user's row.
- **Why**: chosen by the agent at the user's request. The two changes do not touch the same value, so nothing has to wait.
- **Depends on**: D5

### D10: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Contract tests for the JSON, the path and the validator; the sign-in rules on the Testcontainers Postgres with really signed test tokens; the endpoint and its schema end to end; that no name or email reaches the log.
- **Alternatives**: none offered
- **Why**: chosen by the agent at the user's request, from `contract/AGENTS.md` §4 and `backend/AGENTS.md` §7
- **Depends on**: none

## Facts

- The Profile card shows name, email and provider, the household its members' names: `docs/design/design.html`, `profileBody`.
- Google's `name` claim "is never guaranteed to be present", `email` needs the `email` scope and may change: https://developers.google.com/identity/openid-connect/openid-connect.
- Apple's `email` claim is the real or the relay address and may be empty for Work & School accounts: https://developer.apple.com/documentation/signinwithapplejs/authorizationi/id_token.
- Apple gives the name only on the first authorization, to the app: https://developer.apple.com/videos/play/wwdc2020/10173/. Read through search results; the pages themselves could not be opened.
- `SignInRequestDto` is used only in `backend/` and the contract's tests, not in `mobile/`.
- `JpaUserRepository.save` writes only the household of an existing user, but Hibernate's update names every column.

## Out of scope

- Editing the name or email, and profile pictures.
- Household name and members: `be-households`.
- Asking the providers for name and email, and sending Apple's name: `app-auth-ui`, `app-auth-connect`.

## Deferred

- What the app shows for a missing name or email: in `app-household-ui`.
- How the app keeps Apple's name when the first sign-in request fails, since Apple does not give it again: in `app-auth-ui`.
