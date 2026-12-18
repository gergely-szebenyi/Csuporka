# Artifact review: api-conventions

**Verdict:** Ready, with accepted risks (no blocker; 6 findings applied, 27 accepted for now)
**Reviewed:** 2026-12-18 (third run, fresh session), schema `decisions-first`, repo kind `code`

Raw findings as the reviewers returned them, before merging:

| Reviewer | Blocker | Major | Minor |
|---|---|---|---|
| Testability | 0 | 7 | 9 |
| Security | 0 | 3 | 2 |
| Hidden assumptions | 0 | 4 | 4 |
| Design contract | 0 | 5 | 1 |

After merging: 33 findings, with 0 blockers, 19 majors and 14 minors. One duplicate was merged (T4 / S5). One finding (A7) was dropped because it challenges D3 and D8. No conflicts between reviewers. One finding (T2) is marked `previously rejected` in part.

This report replaces the second-run report. That run's findings were all applied or rejected. The run marks below compare with it.

Several fixes need a choice that `decisions.md` does not cover yet. Task 1.1 says such a choice goes into `decisions.md` as a new decision first. The findings that need one say so: S3, A4, T7 (recommended option) and T1 (alternative).

Related findings, which can all be applied together:
- **Engine retries:** T1 (spec scenarios), D4 (task 2.5) and A4 (which requests may be resent). If A4 is accepted, D4's new text for task 2.5 uses A4's wording ("any request that changes data").
- **Today from the backend:** A1 (first load), T14 (backend scenario) and D5 (planner chunks).
- **Current household:** D2 (task note for `be-common`) and S4 (scenario for the household left behind).
- **Logs:** S1 (database error details) and T6 (log level in the test).
- **Access-token expiry:** D1 (Spring's 60-second clock skew) and T13 (the boundary at exactly 15 minutes).
- **Concurrency:** T5 (plan and shopping list) and T15 (item deleted during a request).
- **Undefined paths outside `/api`:** D3 is related to the earlier S3, which was rejected. D3 does not reopen it: its fix is a task note that follows D22 and D52.

## Findings

### T1: Engine-level retries and "server receives exactly once" cannot be tested at an allowed mobile test level
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** recurring (the second run's T3 added the engine rule but left the scenario as it was) · Related: D4, A4
- Severity: major. D14 is the only rule that guards against duplicate creates, and as written its test cannot be written. Implementers will skip it or test something weaker.
- Location: specs/contract/api-conventions/spec.md > Creates are not resent automatically > Scenario "Connection drops after sending"
- Current text: "**THEN** the server receives the request exactly once" and "The app's HTTP engines SHALL have their own retries turned off."
- Problem: Mobile tests never reach a server (`mobile/AGENTS.md` §6). `MockEngine` replaces the HTTP engine, so the engine's own connection retries are never exercised. OkHttp's `retryOnConnectionFailure` is on by default. A MockEngine test that counts calls passes even when OkHttp retries a dropped POST. The scenario also checks a create and a sign-in in one scenario.
- Failure scenario: `app-api-client` builds the OkHttp engine with default settings. Every MockEngine test passes. In production, a dropped connection makes OkHttp resend the POST, and a duplicate recipe is created.
- Proposed fix (specs/contract/api-conventions/spec.md): replace the scenario with:
  ```
  #### Scenario: Engine retries are off
  - **WHEN** the app's HTTP client is built for Android or iOS
  - **THEN** its engine is configured not to retry a request on a connection failure (on Android, OkHttp's `retryOnConnectionFailure` is false)

  #### Scenario: Connection drops after sending a create
  - **WHEN** the network edge fails a create request with an I/O error after it was sent
  - **THEN** the network edge saw the request exactly once and the app shows an error

  #### Scenario: Connection drops after sending a sign-in
  - **WHEN** the network edge fails a sign-in request with an I/O error after it was sent
  - **THEN** the network edge saw the request exactly once and the app shows an error
  ```
  Alternative: allow a local fake HTTP server, such as OkHttp MockWebServer, in mobile tests. That is a library decision for the user (`mobile/AGENTS.md` §2).
- Upstream: no
- Test sketch:
  - Level: unit (engine configuration) plus integration (MockEngine)
  - Arrange and act: build the production `HttpClient` factory for Android and inspect the OkHttp configuration. Separately, a MockEngine handler throws `IOException` for a POST.
  - Passes when: `retryOnConnectionFailure == false`, and the handler counted 1 call.
  - Fails when: the factory keeps OkHttp's default (`true`), or the Ktor `HttpRequestRetry` plugin is installed for POST and the handler counts 2 or more.

### T2: No scenario for `null` or a wrong JSON type, and Jackson's defaults accept the wrong type
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** previously rejected in part. The scenario "Number where text is expected" and the coercion concern are the same as the second run's conflict C1, where the user chose "No separate coercion scenario and no task note: only a buggy client could send a number as text, and the app is ours." The scenario "Null in a field that is not nullable" and the wording change are new.
- Severity: major. With Spring's default Jackson setup, the backend accepts `"name": 123` as `"123"`, while the contract's serializer rejects it. No scenario catches the difference.
- Location: specs/contract/api-errors/spec.md > Malformed requests
- Current text: "holds `null` in a field that is not nullable, or holds a value that cannot be read as its type, such as text instead of a number"
- Problem: The only scenarios cover a missing field, a malformed UUID and an unknown key. The other two cases the requirement promises have none: `null` in a field that is not nullable, and a JSON value of the wrong type. The example "text instead of a number" is the direction Jackson already rejects. Jackson's default scalar coercion accepts a number or a boolean where text is expected, so the two serializers disagree. D46 names the same risk for keys.
- Failure scenario: `be-common` keeps Jackson's defaults. A buggy client sends `"name": 123`, the backend stores a recipe named `123`, and every test still passes.
- Proposed fix (specs/contract/api-errors/spec.md, add to "Malformed requests"):
  ```
  #### Scenario: Null in a field that is not nullable
  - **WHEN** the backend receives a recipe with the name `null`
  - **THEN** the request is rejected with `MALFORMED_REQUEST` and nothing is stored

  #### Scenario: Number where text is expected
  - **WHEN** the backend receives a recipe whose name is the JSON number `123`
  - **THEN** the request is rejected with `MALFORMED_REQUEST` and nothing is stored
  ```
  Also change "such as text instead of a number" to "such as a number or boolean where text is expected".
- Upstream: no
- Test sketch:
  - Level: integration (backend, Testcontainers)
  - Arrange and act: POST raw JSON `{"name":123,...}` to create a recipe.
  - Passes when: the response is 400 `MALFORMED_REQUEST` and the recipe count is unchanged.
  - Fails when: Jackson's `ALLOW_COERCION_OF_SCALARS` is left on, and the test sees 201 with the name `"123"`.

### T3: No scenario for a 401 that must not start a refresh on an ordinary request
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: major. Ktor's `Auth` bearer plugin refreshes on any 401, as task 2.7 notes, and the current scenarios would not catch that.
- Location: specs/contract/api-auth-tokens/spec.md > The app refreshes once after a 401
- Current text: "A 401 with any other code, or whose body is not a readable problem, SHALL NOT start a refresh."
- Problem: The only negative scenario is "Rejected sign-in". An implementation that leaves sign-in out of the Auth plugin but refreshes on every other 401 passes it. The case the second run added, a 401 whose body is not a readable problem, has no scenario at all.
- Failure scenario: The proxy answers a recipe request with a 401 HTML page. The app refreshes, which rotates the token, and repeats the request. A wrong implementation passes the whole suite.
- Proposed fix (specs/contract/api-auth-tokens/spec.md, add):
  ```
  #### Scenario: 401 without a readable problem
  - **WHEN** a request for the recipe collection gets 401 with an empty or HTML body
  - **THEN** the app sends no refresh request, does not repeat the request, keeps both tokens and reports the request as failed

  #### Scenario: 401 with another code
  - **WHEN** a request for the recipe collection gets 401 with a problem whose code is `INVALID_REFRESH_TOKEN`
  - **THEN** the app sends no refresh request and does not repeat the request
  ```
- Upstream: no
- Test sketch:
  - Level: integration (MockEngine)
  - Arrange and act: the MockEngine returns 401 with `text/html` for GET recipes and counts calls to the refresh path.
  - Passes when: the refresh count is 0 and GET recipes is called once.
  - Fails when: Ktor `Auth { bearer { refreshTokens {...} } }` is used unchanged, and the test sees refresh count 1 and GET recipes count 2.

### T4 / S5: The "tokens only to the backend" rule has no redirect scenario, and the existing scenario has no clear setup
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** recurring (the second run's S6 added the rule, with a direct-request scenario only)
- Severity: major (T4; S5 rated it minor). D55 exists because a leaked access token is enough to delete the account. The redirect case it names explicitly is not tested.
- Location: specs/contract/api-auth-tokens/spec.md > Access tokens travel in the Authorization header > Scenario "Request to another host"
- Current text: "**WHEN** the app sends a request to a host other than the backend / **THEN** the request carries no `Authorization` header"
- Problem: The API client is bound to the base URL, so the scenario does not say how a request to another host comes about. Two testers could write different tests, or a test that cannot fail. The redirect case has no scenario. A 307 or 308 redirect also resends the refresh token in the body. With Ktor, the Auth plugin attaches the bearer token on every send, redirect follow-ups included.
- Failure scenario: The backend or the proxy answers with a 307 to `https://other.example/`. The Ktor redirect plugin follows it with the `Authorization` header or the refresh body still attached. No test sees this.
- Proposed fix (specs/contract/api-auth-tokens/spec.md): replace the scenario with:
  ```
  #### Scenario: Redirect to another host
  - **WHEN** a request for the recipe collection is answered with a redirect to a host other than the backend's base URL
  - **THEN** the app sends nothing to that host, or sends it without an `Authorization` header

  #### Scenario: Refresh redirected to another host
  - **WHEN** a refresh request is answered with a 307 redirect to a host other than the backend's base URL
  - **THEN** no request carrying the refresh token reaches that host
  ```
  S5's version, as a single scenario: "**WHEN** a request to the backend, including a refresh, is answered with a redirect to another host / **THEN** the app either does not follow it, or the request it sends to that host carries no `Authorization` header and no refresh token".
- Upstream: no
- Test sketch:
  - Level: integration (MockEngine)
  - Arrange and act: the MockEngine answers the backend host with a 302 or 307 `Location: https://other.example/x` and records every request it receives for `other.example`.
  - Passes when: no recorded `other.example` request has an `Authorization` header or a refresh token in its body.
  - Fails when: the client follows redirects with the default plugins and the bearer header attached, and the recorded request shows `Authorization: Bearer …`.

### T5: The new concurrency scenarios for plan and shopping list do not require the requests to overlap
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** recurring (the second run's S2/T2 added the scenarios and gave a concurrency note to `be-auth` only)
- Severity: major. The 100-item limit is a check-then-insert race that no unique constraint prevents. A sequential test passes against a broken implementation.
- Location: specs/contract/domain-plan/spec.md > At most one plan entry per day > "Same day planned at the same time"; specs/contract/domain-shopping-list/spec.md > Manual items > "Last free place taken at the same time"; tasks.md
- Current text: "**WHEN** ten requests to plan a recipe for the same empty date are sent at once" / "**WHEN** the list holds 99 manual items and ten add requests are sent at once"
- Problem: A test cannot check "at once". Task 2.4 spells out "with all started before any finishes; sending them one after the other does not count" for `be-auth` only. There is no matching note for `be-planner` or `be-shopping`, so those chunks may test the requests one after the other, and a count-then-insert implementation passes.
- Failure scenario: `be-shopping` counts manual items and then inserts. Its test sends ten requests in a loop and passes. Two members adding at the same moment produce 101 items.
- Proposed fix: in both scenarios, change "are sent at once" to "are sent concurrently, all started before any has finished". In tasks.md, add:
  ```
  - [ ] 2.9 In `docs/breakdown/chunks/16-be-planner.md` and `20-be-shopping.md`, note that the tests for `domain-plan` "Same day planned at the same time" and `domain-shopping-list` "Last free place taken at the same time" send the requests concurrently against the Testcontainers Postgres, all started before any finishes; sending them one after the other does not count. Verify: both chunks carry the note and name the scenario.
  ```
- Upstream: no
- Test sketch:
  - Level: integration (backend, Testcontainers)
  - Arrange and act: seed 99 manual items, hold 10 threads at a latch, release them, and send the POSTs.
  - Passes when: exactly 1 response is 201, 9 are 409 `LIMIT_REACHED`, and the database holds 100 items.
  - Fails when: the service runs `count < 100` and then `insert` without a lock, and the test sees 101 rows and two or more 201s.

### T6: The backend log scenario passes at the default log level even when libraries log tokens
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: S1
- Severity: major. The requirement explicitly covers SQL parameter and request logging, which only write at DEBUG or TRACE. A test at INFO cannot fail for them.
- Location: specs/contract/api-auth-tokens/spec.md > Logs hold no tokens or personal data > Scenario "Sign-in logged by the backend"
- Current text: "**WHEN** the backend logs a sign-in / **THEN** the log contains no email address, name or token"
- Problem: The scenario sets no log level. The app scenarios say "debug build", but the backend scenario does not. At INFO, Hibernate's bind-parameter logging (TRACE) and the payload logging of `CommonsRequestLoggingFilter` (DEBUG) write nothing, so the test passes whatever those libraries would write once the level is raised. The household name counts as personal data but has no scenario.
- Failure scenario: A developer sets `org.hibernate.orm.jdbc.bind=TRACE` on the VPS to debug a problem, and refresh-token hashes and email addresses reach the log. The test never ran at that level.
- Proposed fix (specs/contract/api-auth-tokens/spec.md): replace the scenario with:
  ```
  #### Scenario: Sign-in logged by the backend at the most detailed level
  - **WHEN** every backend logger is set to its most detailed level and a user signs in, refreshes, and creates a shared household with a name
  - **THEN** the log contains none of the provider token, access token, refresh token, the user's email address, the user's name or the household's name
  ```
- Upstream: no
- Test sketch:
  - Level: integration (backend, Testcontainers, log capture)
  - Arrange and act: set the root and library loggers to TRACE, run sign-in, refresh and create-household with known marker values, and capture the output.
  - Passes when: none of the marker strings appear in the output.
  - Fails when: request logging with payload is on, or the Hibernate binder is at TRACE, and the test finds the refresh token or the email in the output.

### T7: An empty or unknown token on refresh or sign-in has no defined result, so the precedence clause cannot be tested
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: major. Two valid tests disagree on `{"refreshToken": ""}`. If the backend answers 400, the app keeps the tokens forever and never reaches the sign-in screen.
- Location: specs/contract/api-errors/spec.md > Error precedence; specs/contract/api-errors/spec.md > Authentication error codes; specs/contract/api-auth-tokens/spec.md > A failed refresh keeps the tokens
- Current text: "On sign-in and refresh, `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN` come after 5. `VALIDATION_FAILED`." and "`INVALID_REFRESH_TOKEN` when the refresh token is unknown, expired, already rotated, or its session has ended."
- Problem: No spec gives a field rule for the refresh token or the provider token, so no request can reach the "VALIDATION_FAILED before INVALID_*" ordering, and a test for it cannot be written. An empty string fits both `REQUIRED` (empty text) and "unknown token". There is also no scenario for an unknown refresh token that was never issued. A 400 on refresh counts as a refresh that "fails other than with INVALID_REFRESH_TOKEN", so the app keeps its tokens and every refresh fails again.
- Failure scenario: The stored refresh token is somehow empty. The backend applies `@NotBlank` and returns 400 `VALIDATION_FAILED`. The app keeps the tokens, and every request fails without the user ever reaching the sign-in screen.
- Proposed fix (recommended; specs/contract/api-errors/spec.md > Authentication error codes): add "Tokens have no field rules: an empty or unknown refresh token gets 401 `INVALID_REFRESH_TOKEN`, and an empty or unverifiable provider token gets 401 `INVALID_PROVIDER_TOKEN`." Also add:
  ```
  #### Scenario: Unknown refresh token
  - **WHEN** a refresh request carries a refresh token that was never issued
  - **THEN** the response is 401 `INVALID_REFRESH_TOKEN`

  #### Scenario: Empty refresh token
  - **WHEN** a refresh request carries the refresh token `""`
  - **THEN** the response is 401 `INVALID_REFRESH_TOKEN`, not 400
  ```
  In "Error precedence", drop the sentence about `VALIDATION_FAILED` and write instead: "On sign-in and refresh, `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN` come after 4. `MALFORMED_REQUEST`." Alternative: give tokens a `REQUIRED` rule, and have the app treat a 400 on refresh like `INVALID_REFRESH_TOKEN`. Either way it needs a decision.
- Orchestrator's note: the recommended option changes the precedence recorded in D36's "Changed" line ("come after 5. `VALIDATION_FAILED`"). It needs a new decision, or a "Changed" line on D36, before the specs change. The alternative keeps D36 as it is.
- Upstream: no
- Test sketch:
  - Level: integration (backend)
  - Arrange and act: POST a refresh with `{"refreshToken":""}` and, separately, with a random 64-character string.
  - Passes when: both return 401 `INVALID_REFRESH_TOKEN`.
  - Fails when: the refresh DTO carries `@NotBlank`, and the test sees 400 `VALIDATION_FAILED`.

### S1: Exception logs can carry emails and names from database error details
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: T6
- Severity: major. The user set a rule of no personal data in any environment (D44). The driver's default setting breaks it on the first constraint violation, while every specified test stays green.
- Location: specs/contract/api-auth-tokens/spec.md > Requirement: Logs hold no tokens or personal data
- Current text: "Logs SHALL NOT contain a user's email address, a user's name or a household's name; a user MAY be identified in a log by their UUID."
- Problem: D38 sends the internal details of a 500 to the server log. By default, PgJDBC puts Postgres's error detail into the exception message. For a not-null or check violation, that detail is "Failing row contains (...)" with every column value. The requirement and its scenarios cover only deliberate log lines and library request and SQL logging, not exception messages.
- Failure scenario: Apple returns the name and email only on the first sign-in (an open question in `be-auth`). A later code path inserts a user row with a missing required value and gets a not-null violation. The backend correctly returns 500 `INTERNAL_ERROR`, but the logged exception contains the user's email and name. The test for scenario "Sign-in logged by the backend" passes, because it checks only the normal sign-in line.
- Proposed fix: in api-auth-tokens/spec.md, append to the requirement text: "This includes exception messages and database error details that the backend logs for an unexpected failure: the database driver SHALL NOT put the values of a failing row or of query parameters into exception messages." Add the scenario:
  ```
  #### Scenario: Database error on a row with personal data
  - **WHEN** saving a user fails in the database with an error that reports the failing row, such as a missing value in a required column
  - **THEN** the response is 500 `INTERNAL_ERROR`, and the server log names the error but contains no email address, name or token
  ```
  In tasks.md 2.3, add: "Also note that the backend's database connection keeps server error details out of exception messages (PgJDBC `logServerErrorDetail=false`), with a test that forces a constraint violation on a row holding an email and checks the captured log."
- Upstream: no

### S2: Provider ID tokens can be replayed; the Apple callback has no owner
**Status:** applied (in `tasks.md`) · **Run:** new
- Severity: major. This is an account takeover if Sign in with Apple ships on Android, and nothing in any chunk would catch it.
- Location: openspec/changes/api-conventions/tasks.md > 2.4
- Current text: "Add to its open questions: provider token verification checks signature, issuer, audience (Csuporka's client IDs) and expiry, and at least one test signs tokens with a test key instead of mocking the verifier."
- Problem: A captured ID token that has not expired still has a valid signature, issuer, audience and expiry, so a replayed token passes all four checks. No nonce binds the token to the sign-in that requested it. `api-conventions` "Endpoints outside the API" names "a sign-in provider's callback" and leaves it to "the chunk that adds one". No chunk adds it: `08-be-auth.md` does not list it, and only `10-app-auth-ui.md` and `18-app-auth-connect.md` mention that it exists.
- Failure scenario: Apple sign-in on Android runs through a web flow. The callback hands the ID token back to the app through a custom-scheme redirect. A malicious app registered for the same scheme receives the token and sends it to sign-in before the token expires. The backend checks signature, issuer, audience and expiry, all of which pass, and issues the attacker a session for the victim's account.
- Proposed fix: in tasks.md 2.4, replace the quoted sentence with: "Add to its open questions: provider token verification checks signature, issuer, audience (Csuporka's client IDs), expiry and a nonce that the app creates for each sign-in and sends with the sign-in request, so that an ID token taken from another sign-in cannot be replayed; at least one test signs tokens with a test key instead of mocking the verifier. If Sign in with Apple ships on Android, add its web-flow callback to `be-auth`'s In scope, with the open question of how the callback hands the result only to the Csuporka app (a verified App Link or an intent with an explicit package, never a bare custom scheme)." Verify: the open question names the nonce, and the callback has an owning chunk.
- Upstream: no

### S3: Lists returned whole, with no item limit, let one account take the backend down
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: major. One free account can exhaust the backend's heap for every user. With no rate limiting (D30), nothing else bounds it.
- Location: specs/contract/api-conventions/spec.md > Requirement: Lists are returned whole
- Current text: "A list SHALL be returned whole, without pagination, in the order its feature spec defines."
- Problem: `domain-recipe` sets no maximum for a household's recipe count. Only manual shopping list items are capped. Every list comes in one response, and each recipe can be about 70 KB (decisions.md, Facts).
- Failure scenario: A script signs in with a free Google account and creates maximum-size recipes. The proxy's body limit allows each one, and nothing limits the rate. After a few thousand recipes, one load of the recipe collection makes the backend build a response of hundreds of MB in memory. The JVM runs out of heap, and the backend goes down for every household. Every reload brings it down again, and the database keeps the data.
- Proposed fix: this needs a user decision, so record it in decisions.md first. Recommended: in api-conventions/spec.md, change the requirement text to "A list SHALL be returned whole, without pagination, in the order its feature spec defines. Every list that users can grow SHALL have a maximum number of items, defined in its domain spec, and a request that would add an item beyond it SHALL be rejected with 409 `LIMIT_REACHED` and change nothing. Data tied to dates, …" (rest unchanged). In api-errors/spec.md, "Conflict error codes", change "`LIMIT_REACHED`, as used in `specs/contract/domain-shopping-list/spec.md`" to "`LIMIT_REACHED` when a list is at its maximum, as used in `specs/contract/domain-shopping-list/spec.md` and any domain spec that defines a maximum". Add a per-household recipe maximum to `domain-recipe` "Recipe fields", with a number the user chooses. For example, 500 keeps the worst-case response near 35 MB. Alternative: accept the risk for v1 and record it in decisions.md as a known gap.
- Orchestrator's note: the hidden-assumptions reviewer listed "Lists stay small enough to return whole" as safe to leave implicit, for honest use. The two reviewers judge different threats, and their fixes do not conflict.
- Upstream: no

### A1: The app cannot ask for the planning window before it knows the backend's today
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: T14, D5
- Severity: major. The app chunk and `be-planner` could each build a different way to load the window, and the "Device clock a day ahead" scenario cannot pass as written.
- Location: openspec/changes/api-conventions/specs/contract/api-conventions/spec.md > "The backend's clock decides today" and "Lists are returned whole"
- Current text: "The app SHALL take today from the backend, which SHALL send it with the plan it returns; the app SHALL NOT work out today from the device clock." and "Data tied to dates, such as the plan, SHALL be requested for a date range"
- Assumption: the app can request the plan window without already knowing today.
- Problem: The plan is requested by date range, and the only source of today is the plan response. On the first load, the app has to choose a range before it knows today, and only the device clock can give it one. Nothing says what happens when the backend's today falls outside the range the app asked for.
- Failure scenario: The device clock is one day ahead. The app asks for device-today to device-today + 6. The response says today is one day earlier. The app lacks the entries for the backend's today, so it shows the wrong window or has no rule for what to do next. `app-planner-connect` and `be-planner` each invent an answer: a second request, a padded range, or a "current window" request without a range.
- Proposed fix: In api-conventions/spec.md, add to "The backend's clock decides today": "When the today in a plan response is not the first day the app asked for, the app SHALL request the plan again for the window from the backend's today to today + 6 days, and SHALL show only that window." Add this scenario: "#### Scenario: First load with a wrong device clock / - **WHEN** the device clock is one day ahead and the app loads the plan for the first time / - **THEN** the app requests the plan again from the backend's today and shows that window". This is recommended because it keeps D13 (range requests). Alternative, which would change D13 and needs a new decision: the backend serves the current window without a date range.
- Upstream: no

### A2: "Always present" fields rely on the contract types having no default values
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new (the second run listed "Contract types have no default values" as safe to leave implicit; this run shows that the planned round-trip tests cannot catch it)
- Severity: major. Idiomatic contract code breaks two scenarios, and the planned round-trip tests cannot detect it. It would surface only when the app and the backend are connected.
- Location: openspec/changes/api-conventions/specs/contract/api-conventions/spec.md > "Documented fields are always present"
- Current text: "Every field a contract type documents SHALL be present in every request and response."
- Assumption: contract properties have no Kotlin default values, or both serializers are set so that a default neither fills in a missing field nor drops a field when writing.
- Problem: kotlinx.serialization leaves out a field whose value equals its default unless `encodeDefaults = true`. Ktor's own `json()` turns that on, but `json(Json { ignoreUnknownKeys = true })` resets it to false, and the "Unknown fields are ignored" rule pushes developers towards that call. Jackson's Kotlin module fills in a missing field from its default. D31's round-trip tests decode what they encoded, so a dropped field reads back as its default and the test still passes.
- Failure scenario: The contract declares `description: String = ""`. The app sends "Recipe with only a name" without a `description` field, which breaks "Request with empty values". Depending on the backend's settings, the request is either accepted silently, which breaks the api-errors scenario "Missing field" (`MALFORMED_REQUEST`), or rejected, and it is the app's most common create.
- Proposed fix: In api-conventions/spec.md "Documented fields are always present", append: "Neither side SHALL fill in a missing field from a default value, and the app SHALL write every field even when its value is empty or equals a default." In tasks.md 2.1, append to the `01-contract.md` note: "The serialization tests check the written JSON text for `\"description\":\"\"` and `[]` fields, not only that a message reads back."
- Upstream: no

### A3: Two updates of the same item at the same time can mix or fail with 500
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: major. It can store a recipe that breaks its own limits, or return 500 for an ordinary edit by two household members.
- Location: openspec/changes/api-conventions/specs/contract/api-conventions/spec.md > "Updates replace the whole item"
- Current text: "those fields SHALL be replaced as a whole with the values sent."
- Assumption: two updates of one item never run at the same moment. `domain-household` "Concurrent changes resolve as last write wins" covers only changes that "arrive one after the other".
- Problem: Replacing child rows, such as ingredient lines, means deleting the old rows and inserting new ones. Under Postgres READ COMMITTED, two such transactions without a lock on the parent row can each insert their own lines. With JPA orphan removal, the second one can instead fail with a stale-state exception.
- Failure scenario: Two members save the same recipe in the same second, one with lines A and B, the other with line C. A later read returns A, B and C, or one save gets 500 `INTERNAL_ERROR`. Two saves of 30 lines each can leave 60 lines, over the limit of 50.
- Proposed fix: In api-conventions/spec.md "Updates replace the whole item", append: "When two updates of the same item are handled at the same time, the item SHALL end up exactly as one of the two requests sent it, never a mix of both, and neither request SHALL get 500 `INTERNAL_ERROR`." Add this scenario: "#### Scenario: Two updates at once / - **WHEN** two members save the same recipe at the same moment, one with the ingredient lines A, B and one with the line C / - **THEN** both get 200, and a later read returns either A, B or only C".
- Upstream: no

### A4: Automatic resends of updates and deletes are not decided, but task 2.5 calls retries answered
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: T1, D4
- Severity: major. Task 2.5 closes the retries question for `app-api-client` while updates and deletes are still open, so a retry plugin is likely to be added.
- Location: openspec/changes/api-conventions/specs/contract/api-conventions/spec.md > "Creates are not resent automatically"; openspec/changes/api-conventions/tasks.md > 2.5
- Current text: "The app SHALL NOT resend a create request on its own, including after a timeout or a lost response." / "note under \"Timeouts and retries\" that the retry rules are answered"
- Assumption: only creates are unsafe to resend.
- Problem: Turning off the engine's retries covers every request, but the spec still allows a Ktor `HttpRequestRetry` plugin for PUT and DELETE. Resending a delete is not harmless here, because the second delete gets 404 (D12). Resending an update after a lost response can overwrite another member's change.
- Failure scenario: The user deletes a recipe on a flaky network and the response is lost. A retry plugin resends the delete, gets 404 `NOT_FOUND`, and the app shows "not found" for a delete that succeeded.
- Proposed fix: This needs a new decision in decisions.md first. Recommended: in api-conventions/spec.md, rename the requirement to "Changes are not resent automatically" and start it with: "The app SHALL NOT resend a request that changes data (a create, an update, a delete or a single-field change) on its own, including after a timeout or a lost response. Only reads MAY be retried." In tasks.md 2.5, change "no automatic resend of creates, sign-in or refresh" to "no automatic resend of any request that changes data, sign-in or refresh". Alternative: allow update and delete resends, and have the app treat a 404 on a resent delete as success.
- Upstream: no

### D1: Spring Security's default 60-second clock skew contradicts "no clock tolerance"
**Status:** applied (in `tasks.md`) · **Run:** new · Related: T13
- Severity: major. The `be-common` chunk builds the decoder from the skill, and the 60-second leeway quietly breaks a scenario that the spec states exactly.
- Location: tasks.md > 2.3 (`04-be-common.md` notes); specs/contract/api-auth-tokens/spec.md > "Access tokens last 15 minutes"
- Current text: "An access token SHALL be accepted until 15 minutes after it was issued and SHALL get 401 `UNAUTHENTICATED` from then on, with no clock tolerance"
- Problem: The `spring-security` skill builds the `JwtDecoder` with `JwtValidators.createDefault()` (SKILL.md line 86). Its `JwtTimestampValidator` allows 60 seconds of clock skew, and D42 names exactly this library default as the rejected alternative. The JWT decoder belongs to `be-common`, but task 2.3 notes only the 401 entry point and the field error shape.
- Failure scenario: `be-common` copies the skill's decoder. A token issued 15 minutes and 1 second earlier is still accepted, which breaks scenario "Token after 15 minutes and 1 second". The app's refresh tests against staging then behave differently from the spec.
- Proposed fix: In tasks.md 2.3, after "...(not the `spring-api-layer` skill's `errors`/`message`).", insert: "Also note that the access-token decoder must validate expiry with zero clock skew (`JwtTimestampValidator(Duration.ZERO)`), not the skill's `JwtValidators.createDefault()`, which allows 60 seconds (`api-auth-tokens`, \"Access tokens last 15 minutes\", D42)." Add to its Verify: "and the zero-skew note is there."
- Upstream: no

### D2: No task tells `be-common` that the household is looked up per request, not read from the token
**Status:** applied (in `tasks.md`) · **Run:** new (follows from the second run's A1, which added D47 but did not carry it to the chunks) · Related: S4
- Severity: major. The principal is built in wave 2, and every feature depends on it. The join is not built until `be-households` in wave 6, so a principal that takes the household from the token would mean rework across every feature module.
- Location: tasks.md > 2.7 (`04-be-common.md` note); specs/contract/api-auth-tokens/spec.md > "Requests act on the user's current household"
- Current text (tasks.md 2.7): "in `04-be-common.md`, note that access-token verification rejects a token whose user no longer exists."
- Problem: `04-be-common.md` lists "Current-user principal with user id and current household id". The Out of scope section of decisions.md also leaves "What the access token carries (e.g. the household ID)" to `be-common`. The natural reading is to put the household ID in a token claim, which breaks D47. No task carries D47 into `04-be-common.md`, `08-be-auth.md` or `22-be-households.md`.
- Failure scenario: `be-common` puts `householdId` in the JWT and fills the principal from it. A user joins a household and, within 15 minutes, saves a recipe. The recipe lands in the old household, which breaks scenario "Request right after joining". The bug only shows up once `be-households` exists.
- Proposed fix: In tasks.md 2.7, replace the quoted clause with: "in `04-be-common.md`, note that access-token verification rejects a token whose user no longer exists, and that the principal's current household is read from the database on every request, never from a token claim (`api-auth-tokens`, \"Requests act on the user's current household\"); in `22-be-households.md`, note that a join must not depend on reissuing tokens for the same reason."
- Upstream: no

### D3: The spec's rules for paths outside `/api` contradict the skill's deny-by-default filter chain, and no task records it
**Status:** applied (in `tasks.md`) · **Run:** new (related to the second run's S3, which was rejected; D3's fix follows D22 and D52 and does not reopen it)
- Severity: major. Following either side without a note gives wrong behavior. Keeping the skill breaks D52. Opening every path outside `/api` without explicit rules exposes whatever is added there later, such as actuator endpoints or the springdoc schema and UI.
- Location: tasks.md > 2.3; specs/contract/api-errors/spec.md > "Unknown routes"
- Current text: "A path outside `/api` that no chunk defines SHALL get 404 `ROUTE_NOT_FOUND`, with or without an access token."
- Problem: The `spring-security` skill's chain uses `authorize(anyRequest, authenticated)` (SKILL.md line 194), and its resource-server bearer resolver runs on every path. Under that chain, `/foo` without a token gets 401, and `/foo` with an expired token also gets 401. Task 2.4 records the bearer-resolver conflict for sign-in and refresh only. Nothing tells `be-common`, which owns the filter chain, that paths outside `/api` need `permitAll` and a skipped resolver. Nothing says that this moves the deny-by-default rule onto each chunk that adds an endpoint outside `/api`.
- Failure scenario: Either `be-common` keeps `anyRequest authenticated` and scenario "Undefined path outside the API" fails, or it adds `/**` permitAll to pass that test. In the second case, a later chunk exposes `/actuator/*` or `/v3/api-docs` with no rule of its own, so they become public.
- Proposed fix: In tasks.md 2.3, add: "Also note that the filter chain protects `/api/**` (except sign-in and refresh) and permits paths outside `/api`, and that the bearer token resolver ignores them, so that an undefined path gets 404 `ROUTE_NOT_FOUND` with or without a token (`api-errors`, \"Unknown routes\"); this replaces the `spring-security` skill's `anyRequest authenticated`, so every endpoint outside `/api` (health check, OpenAPI schema, provider callback, any actuator endpoint) needs its own explicit rule, added by the chunk that adds it (`api-conventions`, \"Endpoints outside the API\")."
- Upstream: no

### D4: The `kmp-data-layer` skill's Ktor client logs tokens and keeps OkHttp's own retries
**Status:** applied (in `tasks.md`) · **Run:** new · Related: T1, A4
- Severity: major. Both patterns would be copied into `app-api-client`. Each breaks a SHALL, and no MockEngine test would catch either one.
- Location: tasks.md > 2.5; specs/contract/api-auth-tokens/spec.md > "Logs hold no tokens or personal data"; specs/contract/api-conventions/spec.md > "Creates are not resent automatically"
- Current text (tasks.md 2.5): "note under \"Timeouts and retries\" that the retry rules are answered (no automatic resend of creates, sign-in or refresh at any layer, one repeat after a refresh: `api-conventions` and `api-auth-tokens`), and that timeouts stay open."
- Problem: The skill's `HttpClientFactory` installs `Logging { level = LogLevel.ALL }` (SKILL.md line 114). That logs the `Authorization` header and every body, refresh tokens and sign-in responses included. The skill also creates the Android engine with `OkHttp.create()` (line 131), which leaves OkHttp's `retryOnConnectionFailure` at its default of true, so OkHttp can resend a request on a stale pooled connection. The specs forbid both, but the change records neither as a skill override. It does record the `Auth` plugin conflict.
- Failure scenario: `app-api-client` follows the skill. Debug logs on a tester's phone hold refresh tokens, which breaks "Request logging in a debug build". On Android, a create can reach the backend twice after a dropped connection, which breaks "Connection drops after sending".
- Proposed fix: Replace tasks.md 2.5 with: "In `docs/breakdown/chunks/05-app-api-client.md`, note under \"Timeouts and retries\" that the retry rules are answered (no automatic resend of creates, sign-in or refresh at any layer, one repeat after a refresh: `api-conventions` and `api-auth-tokens`), and that timeouts stay open. Also note two overrides of the `kmp-data-layer` skill: the OkHttp engine is created with `retryOnConnectionFailure(false)` and no `HttpRequestRetry` plugin is installed (`api-conventions`, \"Creates are not resent automatically\"); the Ktor `Logging` plugin never uses `LogLevel.ALL` or `BODY` on auth requests and sanitizes the `Authorization` header (`api-auth-tokens`, \"Logs hold no tokens or personal data\"). Verify: the question names both specs, still lists timeouts as open, and both overrides are noted."
- Upstream: no

### D5: The planner chunks still say "paged history", and nothing says today comes from the backend
**Status:** applied (in `tasks.md`) · **Run:** new · Related: A1, T14
- Severity: major. `app-planner-ui` builds the repository interface and ViewModel before any connect chunk exists. If it computes today from the device clock, the fix means rework in the UI, connect and backend chunks.
- Location: tasks.md > 2.7; specs/contract/api-conventions/spec.md > "The backend's clock decides today"
- Current text (tasks.md 2.7): "In `docs/breakdown/chunks/16-be-planner.md`, replace paging with \"history by date range\" and point to `api-conventions`, \"Lists are returned whole\";"
- Problem: D48 adds a new public data element: the backend sends today with the plan, and the app must not derive today from the device clock. No task puts this in `16-be-planner.md` (which must send it), `13-app-planner-ui.md` ("today highlighted", "one week ahead of today") or `24-app-planner-connect.md`. Those two app chunks also still say "paged history" ("Indefinite backwards scrolling (paged history)", "Planner with paged history"), and the task updates only `16-be-planner.md`.
- Failure scenario: `app-planner-ui` designs a repository that returns only plan entries, and the ViewModel uses `Clock.System` in Budapest time. `be-planner` returns no today. With the device clock a day ahead, the app shows the wrong window, which breaks "Device clock a day ahead". Adding the field later touches the contract type, the backend, the repository and the ViewModel.
- Proposed fix: In tasks.md 2.7, after the `16-be-planner.md` clause, insert: "also note there that the plan response carries today as the backend decides it (`api-conventions`, \"The backend's clock decides today\"); in `13-app-planner-ui.md` and `24-app-planner-connect.md`, replace \"paged history\" with \"history by date range\" (`api-conventions`, \"Lists are returned whole\") and note that today and the planning window come from the plan the backend returns, never from the device clock (`api-conventions`, \"The backend's clock decides today\");" Update the matching summaries in `graph.json` and `graph.html` as in 2.6.
- Upstream: no

### T8: Truncating timestamps to milliseconds and returning the same value on a later read are not tested
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. The gap is real but narrow: a wrong rounding, or a create response that differs from the read, shows up as a 1 ms mismatch.
- Location: specs/contract/api-conventions/spec.md > Timestamps are UTC with milliseconds
- Current text: "A more precise time SHALL be cut to milliseconds, not rounded, and a later read SHALL return the same value as the response that created it."
- Problem: Both scenarios use times that are already whole milliseconds, so rounding and truncation give the same result. No scenario compares the create response with a later read. The test input needs a controlled backend clock, which the spec does not mention.
- Failure scenario: The create response is serialized from the in-memory `Instant` and rounded, while the read comes from Postgres and is truncated. The app's "updated at" value differs between the two responses, and no test notices.
- Proposed fix (specs/contract/api-conventions/spec.md, add):
  ```
  #### Scenario: Sub-millisecond time
  - **WHEN** a recipe is created while the backend's clock reads `2026-12-18T09:15:30.123999Z`
  - **THEN** the create response and a later read both give the created time `2026-12-18T09:15:30.123Z`
  ```
- Upstream: no
- Test sketch: integration (backend, fixed `Clock` at `.123999`); create a recipe, then GET it. Passes when both bodies say `.123Z`. Fails when the formatter rounds and the create response says `.124Z`.

### T9: "Without normalization" and "without trimming" have no scenario
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. A trimming or normalizing implementation passes every current scenario.
- Location: specs/contract/api-conventions/spec.md > Text length is counted the same on both sides
- Current text: "as sent, without normalization ... A text SHALL be stored and returned as sent, without trimming."
- Problem: The scenarios test only emoji counting. Spring's `StringTrimmerEditor`, a trimming Jackson deserializer, and NFC normalization all pass them.
- Failure scenario: The backend trims ` Lecsó `. The app's validator counted the spaces, so the two sides disagree on the length, and the user's text comes back changed.
- Proposed fix (specs/contract/api-conventions/spec.md, add):
  ```
  #### Scenario: Surrounding spaces are kept
  - **WHEN** a recipe is saved with the name ` Lecsó `
  - **THEN** a later read returns the name ` Lecsó ` with both spaces

  #### Scenario: Combining accent is counted as sent
  - **WHEN** the backend receives a recipe name of 99 letters followed by `e` and a combining acute accent (U+0301)
  - **THEN** it rejects it with `TOO_LONG` and the maximum 100
  ```
- Upstream: no
- Test sketch: integration (backend). Save ` Lecsó ` and read it back, then send the 101-code-unit name. Passes when the spaces are kept and the second request gets 400 `TOO_LONG`. Fails when the backend trims, or normalizes to NFC (100 code units), and the test sees `Lecsó` or 201.

### T10: No test that a UUID or created time sent in the body is ignored
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. The scenarios check the household, but not the UUID or the timestamps that the requirements also name.
- Location: specs/contract/api-conventions/spec.md > Updates replace the whole item > "Backend fields stay"; > Created items belong to the caller's household
- Current text: "Its UUID, household, and created and updated times SHALL NOT be taken from the request body."
- Problem: "Backend fields stay" sends no body values for these fields, and "Body names another household" covers only the household. A backend that maps a shared DTO with `id` or `createdAt` straight onto the entity passes.
- Failure scenario: A create body carrying `"id":"<existing recipe of household A>"` makes `save()` overwrite that recipe, or a `createdAt` from the body is stored.
- Proposed fix (specs/contract/api-conventions/spec.md): in "Backend fields stay", change WHEN to "**WHEN** a recipe created at `2026-12-18T09:00:00.000Z` is updated at `2026-12-18T09:05:00.000Z` with a body that also carries a different UUID and the created time `2000-01-01T00:00:00.000Z`". Under "Created items belong to the caller's household", add:
  ```
  #### Scenario: Body carries a UUID
  - **WHEN** a recipe is created with a body that carries the UUID of an existing recipe
  - **THEN** the new recipe gets a new UUID and the existing recipe is unchanged
  ```
- Upstream: no
- Test sketch: integration (backend). POST a recipe with an extra `id` equal to an existing recipe's UUID. Passes when the response UUID is new and the existing recipe's name is unchanged. Fails when the entity is built from the request with its `id`.

### T11: "One field error for every field that breaks a rule" has no scenario with several fields
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. The clients validate first, so the reach is limited, but an implementation that stops at the first error passes.
- Location: specs/contract/api-errors/spec.md > One field error per field
- Current text: "The list SHALL hold one field error for every field that breaks a rule."
- Problem: The only scenario has one broken field.
- Failure scenario: A hand-written validator returns only the first error. The app shows one problem, the user fixes it and gets a second rejection, and no test notices.
- Proposed fix (specs/contract/api-errors/spec.md, add):
  ```
  #### Scenario: Two fields break rules
  - **WHEN** a recipe is saved with the name `""` and a description of 5001 characters
  - **THEN** the response has exactly two field errors: `name` with `REQUIRED` and `description` with `TOO_LONG`
  ```
- Upstream: no
- Test sketch: integration (backend). POST the recipe above. Passes when `fieldErrors` has exactly those two entries. Fails when validation stops at the first error.

### T12: Query parameters have no scenario for a missing parameter
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. Spring's own default for a missing parameter is a generic 400 without the code.
- Location: specs/contract/api-errors/spec.md > Query parameters follow the body rules
- Current text: "A query parameter that is missing or cannot be read as its type SHALL get 400 `MALFORMED_REQUEST`"
- Problem: Only the "cannot be read" case has a scenario. `MissingServletRequestParameterException` needs its own mapping.
- Failure scenario: A plan request without its end date gets Spring's default problem, which has no `code`, so the app falls back to handling it by status.
- Proposed fix (specs/contract/api-errors/spec.md, add):
  ```
  #### Scenario: Missing end date
  - **WHEN** the plan is requested with a start date and no end date
  - **THEN** the response is 400 `MALFORMED_REQUEST` with an empty list of field errors
  ```
- Upstream: no
- Test sketch: integration (backend). GET the plan without the end parameter. Passes when the response is 400 with the code `MALFORMED_REQUEST`. Fails when no handler maps the missing-parameter exception.

### T13: The access-token boundary at exactly 15 minutes is not tested
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: D1
- Severity: minor. D42 says "from then on", but common JWT checks still accept a token at exactly `exp`.
- Location: specs/contract/api-auth-tokens/spec.md > Access tokens last 15 minutes
- Current text: "SHALL get 401 `UNAUTHENTICATED` from then on, with no clock tolerance"
- Problem: The scenarios at 14:00 and 15:01 leave out the boundary. A `now.after(exp)` check accepts a token from 15:00.000 to 15:00.999.
- Failure scenario: An implementation with a strictly-after check passes both scenarios but breaks the decision.
- Proposed fix (specs/contract/api-auth-tokens/spec.md, add):
  ```
  #### Scenario: Token at exactly 15 minutes
  - **WHEN** a request carries an access token issued at `09:00:00.000` and the backend's clock reads `09:15:00.000`
  - **THEN** the response is 401 `UNAUTHENTICATED`
  ```
- Upstream: no
- Test sketch: integration (backend, fixed `Clock`). Issue a token at T, set the clock to T + 900 s, and call GET recipes. Passes on 401. Fails when the check uses `now > exp` and the test sees 200.

### T14: "The backend sends today with the plan" has no backend scenario
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: A1, D5
- Severity: minor. The app side is tested. A backend that sends the UTC date would only be caught by hand.
- Location: specs/contract/api-conventions/spec.md > The backend's clock decides today
- Current text: "The app SHALL take today from the backend, which SHALL send it with the plan it returns"
- Problem: "Device clock a day ahead" tests only the app. Nothing checks that the today in the plan response is the Budapest date.
- Failure scenario: `be-planner` sends `LocalDate.now(clock)` with a UTC clock. Between 00:00 and 01:00 Budapest time (02:00 in summer), the app shows yesterday's window.
- Proposed fix (specs/contract/api-conventions/spec.md, add):
  ```
  #### Scenario: Today in the plan response
  - **WHEN** the plan is requested while the backend's clock reads `2026-12-18T23:30:00.000Z`
  - **THEN** the response gives today as `2026-12-19`
  ```
- Upstream: no
- Test sketch: integration (backend, fixed `Clock`). Set the clock to 23:30Z and GET the plan. Passes when today is `2026-12-19`. Fails when today is computed in UTC.

### T15: "Items deleted during a request" depends on timing that the test cannot control
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: T5, A8
- Severity: minor. The scenario fails only if the race actually happens, and nothing says how to make it happen.
- Location: specs/contract/api-errors/spec.md > Items deleted during a request > "Recipe deleted during planning"
- Current text: "**WHEN** a recipe is deleted while a plan entry for it is being created"
- Problem: The scenario sets no ordering and no repetition, so a single run almost never hits the window. It passes even when a foreign-key violation would surface as a 500.
- Failure scenario: The plan insert hits a foreign-key violation, which maps to 500. The test passes because the requests never overlapped.
- Proposed fix (specs/contract/api-errors/spec.md): change WHEN and THEN to "**WHEN** a recipe delete and a plan request for it are sent concurrently, all started before either has finished, repeated 50 times / **THEN** every plan response is 201 or 404 `NOT_FOUND`, never 500, and after each round no plan entry refers to the deleted recipe". Add the same concurrency note to `16-be-planner.md` as in T5.
- Upstream: no
- Test sketch: integration (backend, Testcontainers). Run 50 rounds of a concurrent DELETE recipe and POST plan entry, both released from a latch. Passes when there is no 500 and no orphan entry. Fails when the foreign-key violation is not mapped.

### T16: Only refresh is tested for ignoring the `Authorization` header, not sign-in
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. Task 2.4 names the trap (the resource server rejects an expired bearer token even on `permitAll` routes), but the spec has no sign-in scenario.
- Location: specs/contract/api-auth-tokens/spec.md > Only sign-in and refresh are public
- Current text: "Sign-in and refresh SHALL ignore the `Authorization` header"
- Problem: A bearer-token resolver that skips only the refresh path passes both scenarios.
- Failure scenario: A user whose session ended signs in again while the app still sends the old expired token, and gets 401 instead of a session.
- Proposed fix (specs/contract/api-auth-tokens/spec.md, add):
  ```
  #### Scenario: Sign-in with an expired access token
  - **WHEN** a sign-in request carries a valid provider token and an access token that expired 5 minutes ago
  - **THEN** the sign-in succeeds
  ```
- Upstream: no
- Test sketch: integration (backend, provider tokens signed with a test key). POST a sign-in with a valid test-signed provider token and `Authorization: Bearer <expired>`. Passes on 200 with tokens. Fails when the resolver is not skipped for sign-in.

### S4: The household rule is tested only for creates, not for losing access to the old household
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: D2
- Severity: minor. The requirement text already covers it, but no scenario pins down the security half, so a split implementation passes the tests.
- Location: openspec/changes/api-conventions/specs/contract/api-auth-tokens/spec.md > Requirement: Requests act on the user's current household
- Current text: "- **WHEN** a user joins another household and, within 15 minutes, creates a recipe with the access token issued before the join"
- Problem: The only scenario checks where a new item lands. Nothing checks that the household the user left becomes not found at once.
- Failure scenario: `be-common` puts the household ID in the token. `be-households` fixes the create path to look up the current household, which makes the scenario pass, but reads still filter by the claim in the token. A user who joined B can still read household A's data, and change it through updates, for up to 15 minutes.
- Proposed fix: add to api-auth-tokens/spec.md under that requirement:
  ```
  #### Scenario: Household left by joining another
  - **WHEN** a member of a shared household A, which has other members, joins household B and, within 15 minutes, requests a recipe of household A with the access token issued before the join
  - **THEN** the response is 404 `NOT_FOUND`
  ```
- Upstream: no

### A5: A late 401 from an old session can be repeated with a new sign-in's token
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. It needs a slow response that outlasts a whole sign-in, but the effect is a write in the wrong account.
- Location: openspec/changes/api-conventions/specs/contract/api-auth-tokens/spec.md > "The app runs one refresh at a time"
- Current text: "A request that gets 401 `UNAUTHENTICATED` for an access token older than the one now stored SHALL be repeated once with the stored access token, without a new refresh."
- Assumption: a stored access token that is newer than the one a request was sent with always belongs to the same session and user.
- Problem: After a logout (D50) or an `INVALID_REFRESH_TOKEN`, the stored token can come from a new sign-in, possibly with a different provider account.
- Failure scenario: Two saves are in flight with an expired token. The first save's refresh gets `INVALID_REFRESH_TOKEN`, and the user signs in with their other account. Then the second save's 401 arrives. The app repeats the save with the new token, and the recipe is created in the other account's household.
- Proposed fix: In api-auth-tokens/spec.md "The app runs one refresh at a time", append: "A request SHALL be repeated with the stored access token only when that token comes from the same sign-in as the token the request was sent with. A request sent with tokens that have since been discarded SHALL be reported as failed and SHALL NOT be repeated."
- Upstream: no

### A6: "One session per device" assumes the tokens never reach a second device
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. The result is a forced sign-in on both devices, not data loss.
- Location: openspec/changes/api-conventions/specs/contract/api-auth-tokens/spec.md > "Each device has its own session"
- Current text: "Each sign-in SHALL start a new session with its own refresh token. A user MAY have several sessions at once, one per signed-in device"
- Assumption: a session's refresh token exists on one device only.
- Problem: The project's `kmp-data-layer` skill keeps the tokens in DataStore under `filesDir` (Android) or `NSDocumentDirectory` (iOS). Default backups and device-to-device transfers copy both locations. They also copy Keychain items that are not marked `ThisDeviceOnly`.
- Failure scenario: The user sets up a new phone from the old one's backup and keeps using both. The first device to refresh rotates the token. The second device's refresh counts as reuse, the session ends, and both devices go to the sign-in screen.
- Proposed fix: In api-auth-tokens/spec.md "Each device has its own session", append: "The app SHALL keep its tokens out of device backups and device-to-device transfers, so that a session's tokens exist on one device only."
- Upstream: no

### A8: Deleting the caller's account or household during a request is not covered
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new · Related: T15
- Severity: minor. It is a rare race, but it can leave a deleted account's data behind or return 500.
- Location: openspec/changes/api-conventions/specs/contract/api-errors/spec.md > "Items deleted during a request"
- Current text: "When the item a request refers to is deleted while the request is being handled"
- Assumption: the caller's household cannot disappear after the access check passes. The household is not "an item the request refers to" (D47), so this requirement does not cover it.
- Problem: When the last member deletes their account, the household is deleted. A create from another device that has already passed the user check then either hits a foreign-key error (500) or, if the module schemas are separate and have no cross-schema foreign key, stores an orphan recipe. Either outcome breaks "A household ends with its last member".
- Failure scenario: The only member deletes the account on the phone while the tablet saves a recipe. The recipe stays in the database after the household is gone.
- Proposed fix: In api-errors/spec.md "Items deleted during a request", change the start to "When the item a request refers to, or the caller's account or household, is deleted while the request is being handled". Add this scenario: "#### Scenario: Last member deleted during a create / - **WHEN** the only member of a household deletes their account on the phone while the tablet's request to create a recipe is being handled / - **THEN** either the recipe is created and then deleted with the household, or the request gets 401 `UNAUTHENTICATED`; no recipe of the deleted household remains".
- Upstream: no

### D6: Other Spring defaults in the `be-common` error handler contradict the spec and are not noted
**Status:** rejected (accepted for now; left to the chunk that implements it) · **Run:** new
- Severity: minor. There is a spec scenario for each case, so `be-common`'s integration tests should catch them. The cost is debugging time.
- Location: tasks.md > 2.3; specs/contract/api-errors/spec.md > "Unknown routes", "Missing items are not found", "Query parameters follow the body rules", "Internal errors reveal no details"
- Current text (tasks.md 2.3): "Also note there that the 401 entry point must write the `api-errors` problem body with `UNAUTHENTICATED`, and that field errors carry `code`/`min`/`max` (not the `spring-api-layer` skill's `errors`/`message`)."
- Problem: The skill's `CommonExceptionHandler : ResponseEntityExceptionHandler` keeps Spring's defaults, and its status table maps "Malformed input" to `VALIDATION_FAILED`. Spring's defaults differ from the spec in these ways:
  - An unsupported method gets 405, but the spec says 404 `ROUTE_NOT_FOUND`.
  - A malformed UUID in a path gets 400 through `MethodArgumentTypeMismatchException`, but the spec says 404 `NOT_FOUND`. A query parameter fails with the same exception and must stay 400 `MALFORMED_REQUEST`, so the handler has to tell path variables from query parameters.
  - Spring's own MVC problems carry no `code` and no field-error list.
  - The resource server's entry point puts the decoder's exception message in the `error_description` of `WWW-Authenticate`. That puts an exception message in an error response.
- Failure scenario: `be-common` follows the skill. `GET /api/recipes/123` returns 400 instead of 404. A `PATCH` to a PUT-only path returns 405. The 401 header for a tampered token reads "Signed JWT rejected: Invalid signature".
- Proposed fix: In tasks.md 2.3, add after the quoted sentence: "Also note the Spring defaults the handler must override: an unsupported method gets 404 `ROUTE_NOT_FOUND`, not 405; a path variable that cannot be read as a UUID gets 404 `NOT_FOUND`, while a query parameter that cannot be read gets 400 `MALFORMED_REQUEST`; every Spring MVC exception gets a `code` and an empty field-error list; malformed input is `MALFORMED_REQUEST`, not the skill's `VALIDATION_FAILED`; and the 401 response's `WWW-Authenticate` header carries no exception message."
- Upstream: no

## Security analysis

### Trust boundaries
- **App to API, authenticated endpoints.** Forged, edited, unsigned, expired or query-string tokens are covered by "Authentication error codes" ("Tampered access token", "Token signed with another key"), "Access tokens last 15 minutes" (no tolerance) and "Token in the query string". No cookies. Covered.
- **Public sign-in (provider ID token to Csuporka session).** The only protection is "fails verification". Task 2.4 lists signature, issuer, audience and expiry, which do not stop the replay of a valid token. No chunk owns the Apple callback. See S2.
- **Public refresh endpoint.** Rotation, the atomic single-use check (with a concurrent test against Postgres, task 2.4) and reuse detection end a thief's chain the next time the real device refreshes. D26 and D27 accept the window until then. Covered.
- **Session lifecycle (logout, account deletion).** "Logout ends the current session" (with "Logout while a refresh is running") and "Account deletion ends every session". After logout, access tokens stay valid for up to 15 minutes, as D29 settles. Covered.
- **Household isolation.** Item UUIDs of another household in the path or body, identity fields in create and update bodies, and the precedence oracle (`VALIDATION_FAILED` before `NOT_FOUND` before 409) are covered. Losing access to the old household after a join has no scenario. See S4.
- **Request parsing.** "Malformed requests", "Unknown fields are ignored", identity fields never taken from the body, and the proxy's body limit with a proxy-only backend port (task 2.8). Nothing limits how many items a household can create, and lists are returned whole. See S3.
- **Error responses.** "Internal errors reveal no details" (including "Failure before the request reaches its endpoint"), "Unreadable body", 401 before `ROUTE_NOT_FOUND`, a malformed UUID treated as not found, and field errors without submitted values. Covered.
- **Backend or proxy responses to the app.** Non-problem bodies are handled by status, only an `UNAUTHENTICATED` problem starts a refresh, and backend text never reaches the user. Covered.
- **App to other hosts.** D55 forbids it, redirects included, but there is only a direct-request scenario. See T4 / S5.
- **Logs, crash reports and telemetry.** Tokens, request logging and SQL parameter logging are covered. Exception messages with database error details are not. See S1.
- **Reverse proxy to backend.** Task 2.8 binds the backend port to localhost or an internal network, and no logic trusts forwarded headers. Covered.
- **Endpoints outside `/api`.** D52 returns 404 for undefined paths, and the chunk that adds an endpoint defines it. The Apple callback has no owning chunk (part of S2).
- **Token storage on the device.** Examined only. It belongs to `app-auth-connect` and is out of scope here. No security finding; A6 covers the session-cloning side.

### Test versus production
- **Only sign-in and refresh are public.** "Logout without a token" pins down logout, and the integration-testing skill tests 401 on every protected route. No gap.
- **Access tokens last 15 minutes.** Spring's `JwtTimestampValidator` defaults to 60 seconds of skew, and the 15m1s scenario fails against that default, so the test does not stay green on a wrong implementation. The design-contract reviewer still asks for a task note (D1), and the testability reviewer asks for the exact boundary (T13).
- **A refresh token works only once / logout racing a refresh.** Task 2.4 names a conditional update or a row lock. Both are transaction-scoped and behave the same through the Supabase pooler. Closed.
- **Reusing a rotated refresh token ends its session.** Task 2.4 overrides the skill's deletion. No gap.
- **Account deletion ends every session.** No chunk plans a cache of the principal. No gap.
- **Requests act on the user's current household.** The test checks only creates. Reads can still filter by a claim in the token. See S4.
- **Created items and updates never take identity fields from the body.** "Body names another household" and "Body names another item" test exactly this. No gap. T10 asks for the UUID and timestamp cases.
- **Missing items are not found.** Fixtures for two households. No gap.
- **Logs hold no tokens or personal data.** Real database failures put "Failing row contains (...)" into exception messages. See S1. T6 adds the log level.
- **Internal errors reveal no details.** Requests rejected before the filter chain get a container error body. At most this reveals the server software, which is too low an impact to raise.
- **Tokens go only to the backend.** A redirect carries the bearer header or the refresh body. See T4 / S5.
- **The app signs out at once on logout.** No gap.

## Assumptions safe to leave implicit
| Assumption | Where it is implied | Why it is safe |
|---|---|---|
| JSON bodies are UTF-8 | All wire formats, `főzelék` keys | RFC 8259 requires UTF-8, and Jackson, Ktor and kotlinx.serialization use it by default. |
| Fixed-list keys such as `főzelék` are in NFC form | api-conventions "Fixed-list keys are the same on both sides" | Every spec file is NFC, and keyboard input produces NFC. A mismatch fails loudly with `MALFORMED_REQUEST` on the first `főzelék` recipe, which the key test in task 2.3 checks. |
| Lists stay small enough to return whole | "Lists are returned whole" | Recipes are entered by hand one at a time, the shopping list is capped at 100 manual items, and the plan is requested by range. (S3 disagrees for a hostile account.) |
| Text never contains U+0000, which Postgres cannot store | "Text length is counted the same on both sides" | Normal input never produces it. If it does, only that request fails, and nothing is stored. |
| Access and refresh tokens are stored in one write | "The app refreshes once after a 401" | A crash between the two writes leads at worst to one forced sign-in, which the spec already accepts in "Next refresh after a lost rotation". |
| The HMAC signing key stays the same across restarts, and staging and production keys differ | "Access tokens last 15 minutes" | If the key changes, every access token gets 401 and a refresh recovers. A token from another environment names a user that does not exist there, so it gets 401. |
| All timestamps and today come from the backend application's clock, not the database server's | "Timestamps are UTC with milliseconds", "The backend's clock decides today" | "A later read SHALL return the same value" and the fixed-time scenario "Backend fields stay" need one controllable clock, so tests catch a timestamp generated by the database. |
| Dates and `HH:mm` are written without locale-dependent formatting | "Calendar days and times of day are in Budapest time" | The serializers write ISO formats regardless of locale, and the format tests in task 2.3 check `2026-12-18` and `10:00`. |
| The reverse proxy does not resend requests to the backend | "Connection drops after sending" | There is one upstream server, and nginx, Caddy and Traefik do not resend non-idempotent requests by default. |
| `Char.isWhitespace()` behaves the same on Kotlin/JVM and Kotlin/Native | D49, "Text length is counted the same on both sides" | They differ only for rare Unicode characters. If they disagree, the backend wins with `REQUIRED`, which the app shows as it shows any rejection. |
| "30 days" is about 720 hours rather than calendar days across daylight saving changes | "Refresh rotates the refresh token" | The scenarios use 29 and 31 days, so a one-hour difference cannot change an outcome. |
| Rotated refresh tokens kept for a session's lifetime stay a small amount of data | "Reusing a rotated refresh token ends its session" | Each device refreshes at most once per 15 minutes of active use, and the user base is household-scale. |

## New abstractions
1. **Problem body with `code` and field errors (`field`, `code`, `min`, `max`):** fine as is. Documented in D16 and D40, and task 2.3 records the override of the skill's shape.
2. **Closed set of field error codes:** fine as is (D19).
3. **Open catalog of general error codes that features extend:** fine as is (D18). It replaces the skill's per-exception codes, which already use stable `SCREAMING_SNAKE_CASE`.
4. **Per-device session, with a session ID claim in the access token:** keep (D25, D29). Task 2.4 records the skill override. The claim design stays with `be-common`.
5. **Rotated refresh tokens kept per session for reuse detection, with an atomic check and rotation:** keep (D26). Task 2.4 overrides the skill's "delete the presented token".
6. **Lookup of the user's current household on every request:** keep (D47), but it is not carried to `be-common`. See D2.
7. **"Today" in the plan response:** keep (D48), but it is not carried to the planner chunks. See D5.
8. **App-side single-flight refresh with logout fencing:** keep (D27, D50). Task 2.7 records the Ktor `Auth` plugin conflict.
9. **Backend JSON settings aligned with the contract serializer (custom Jackson 3 setup):** keep (D46, D31). Task 2.3 adds format tests, including one for the `is` prefix on booleans.

## Coverage
- Artifacts reviewed: `proposal.md`, `specs/contract/api-auth-tokens/spec.md`, `specs/contract/api-conventions/spec.md`, `specs/contract/api-errors/spec.md`, `specs/contract/domain-household/spec.md`, `specs/contract/domain-plan/spec.md`, `specs/contract/domain-recipe/spec.md`, `specs/contract/domain-shopping-list/spec.md`, `tasks.md`, and `decisions.md` (D1–D55, as settled decisions). There are no non-standard artifacts.
- Missing artifacts: `design.md`. The schema lists it, and `openspec status` shows it as ready but not written. Reviewers took the rationale from `decisions.md`.
- Testability: 58 requirements and 135 scenarios checked. The findings touch 18 requirements and 7 scenarios. Not flagged because they cannot be tested by design: "Endpoints share a base path" (a process rule), "Times of day across daylight saving changes" (a review gate), and the codes `TOO_SHORT`, `INVALID_VALUE` and `REQUIRED` for a list, which no current field rule can produce. Task Verify lines are checkable.
- Security: 13 trust boundaries and 12 invariants examined.
- Hidden assumptions: every area on the list checked. Nothing to report for platform (Android and iOS only), resources (no quotas; no rate limiting by D30) or data migration (no data yet).
- Design contract: code mode. The backend and mobile builds are template skeletons and `contract/` does not exist yet, so the comparison was against the project skills (`spring-security`, `spring-api-layer`, `kmp-data-layer`, `kmp-error-handling`), `backend/AGENTS.md`, `mobile/AGENTS.md`, `openspec/config.yaml` and 11 breakdown chunks. Every MODIFIED header matches its main spec, the proposal's requirement lists match the spec headings, and `openspec validate api-conventions --strict` passes.
- The library behavior named in the findings comes from the reviewers' knowledge of library defaults, not from running anything: Jackson coercion, the PgJDBC `logServerErrorDetail` setting, OkHttp retries, the Ktor Auth, Logging and redirect plugins, kotlinx `encodeDefaults`, and Spring's `JwtTimestampValidator` and MVC exception defaults. The orchestrator checked the skill lines cited in D1, D3 and D4 and the chunk lines cited in D2 and D5.
- Reviewers that did not complete: none
- Findings dropped because their evidence did not exist: 0
- Findings dropped because they challenged decisions.md: 1. A7 ("A success response the app cannot read has no defined outcome") rests on an older app build meeting a newer backend. D3 settles that the user installs every build, and D8 was withdrawn because "no older app meets a new key".
- Severities: unchanged, except the merged T4 / S5, which takes T4's major.

## Applied changes
2026-12-19. The user chose to stop reviewing and left the triage to the orchestrator. The six findings that prevent rework across chunks or close a security gap were applied as notes in `tasks.md`; the other 27 were accepted for now and left to the chunks that implement them.

- Files changed: `tasks.md` only.
  - 2.3: zero clock skew for the access-token decoder (D1), and the filter chain protects `/api/**` and permits paths outside `/api` (D3).
  - 2.4: nonce in provider token verification, and an owner for the Apple web-flow callback (S2).
  - 2.5: `kmp-data-layer` overrides for OkHttp retries and Ktor logging (D4).
  - 2.7: today in the plan response and "history by date range" in `16-be-planner.md`, `13-app-planner-ui.md`, `24-app-planner-connect.md` and the graph summaries (D5); the household is read per request in `04-be-common.md`, and joins do not depend on reissued tokens in `22-be-households.md` (D2).
  - No checkbox changed. No spec changed.
- Stale non-standard artifacts the user chose not to update: none (the change has none).
- Contradictions with decisions.md: none. Every applied note carries out an existing decision (D42, D52/D22, D14/D44, D48/D13, D47) or routes an open question to `be-auth` (Out of scope).
- Accepted risks (no blockers; all major or minor): T1, T2, T3, T4/S5, T5, T6, T7, S1, S3, A1, A2, A3, A4 (major); T8–T16, S4, A5, A6, A8, D6 (minor). The implementing chunks write the tests these findings ask for. S3 (no recipe maximum) and A4 (resends of updates and deletes) are open product choices, not recorded in `decisions.md`.
- `openspec validate api-conventions --strict`: valid.
