# Decisions: app-api-client

Chunk: app-api-client
Chosen by the agent on 2026-12-29 at the user's request: the user asked for the plan with the recommended options, without a decision interview, to be corrected later if needed. Every decision below is therefore "chosen by the agent at the user's request".

## Summary

The app gets its HTTP pipeline: one Ktor client that sends requests to the backend of the build's environment, reads and writes bodies with the contract's JSON configuration, and turns every outcome into the app's `Result` and `DataError`. No screen uses it yet; `app-auth-connect` is the first user. The change also lets local builds reach a local backend over plain HTTP.

## Decisions

### D1: One change

- **Question**: Is the chunk one OpenSpec change or several?
- **Decision**: One change, `app-api-client`, covering the whole chunk.
- **Alternatives**: Two changes, the client first and the environments after it.
- **Why**: The chunk is size S, and the client cannot be tried without a base URL.
- **Depends on**: none

### D2: Libraries

- **Question**: Which Ktor version and artifacts does `:shared` use?
- **Decision**: Ktor 3.6.3, the latest stable release, through the shared catalog: `ktor-client-core`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`; `ktor-client-okhttp` on Android, `ktor-client-darwin` on iOS; `ktor-client-mock` in tests, with `kotlinx-coroutines-test` for `runTest`.
- **Alternatives**: The CIO engine on both platforms, which uses neither platform's own network stack.
- **Why**: These are the engines of the `kmp-data-layer` skill.
- **Depends on**: none

### D3: No HTTP logging

- **Question**: Does the client log requests?
- **Decision**: No. The Ktor `Logging` plugin is not installed in any build.
- **Alternatives**: Logging in local builds at `HEADERS` level, with `Authorization` sanitized.
- **Why**: It meets "Logs hold no tokens or personal data" with nothing to keep safe. It can be added when someone needs it.
- **Depends on**: none

### D4: Timeouts

- **Question**: How long does the app wait?
- **Decision**: 10 seconds to connect, 30 seconds between two data packets, and 30 seconds for the whole request. One setting for every request. On iOS only the last two apply, because the Darwin engine has no connect timeout.
- **Alternatives**: 15 seconds for the whole request, which may fail on a slow mobile network; the engines' defaults, which differ per platform.
- **Why**: The API's responses are small, and 30 seconds is the limit of a reasonable wait.
- **Depends on**: D2

### D5: Retries and redirects

- **Question**: Does the client ever send a request again, or to another address?
- **Decision**: No `HttpRequestRetry` plugin. OkHttp is created with `retryOnConnectionFailure(false)`. The client does not follow redirects; a 3xx response is an error (D8). The iOS engine has no retry switch: according to Apple, `URLSession` retries only idempotent requests, never a `POST`. The contract requirement "Creates are not resent automatically" is reworded to allow this.
- **Alternatives**: Leaving the contract's sentence as it is, which iOS cannot meet; following redirects, which risks sending a token to another host.
- **Why**: Creates, sign-in and refresh are all `POST`. A repeated `GET`, `PUT` or `DELETE` leaves the same data behind.
- **Depends on**: D2

### D6: Base URLs

- **Question**: Which address does each environment use?
- **Decision**:
  - `local`: `http://<host>:8080`. The host is `10.0.2.2` on Android (the emulator's name for the Mac) and `localhost` on iOS (the simulator).
  - `staging`: `https://staging.csuporka.invalid`, and `production`: `https://csuporka.invalid`. `.invalid` names never resolve, so these builds report "no connection" until `infra-vps` picks the domains and replaces them.
- **Alternatives**: Failing a staging or production build until the domains exist, which breaks `specs/mobile/mobile-build`, "A build belongs to one environment".
- **Why**: The domains are an open question of `infra-vps`.
- **Depends on**: none

### D7: Physical devices

- **Question**: How does a phone reach the backend on the developer's Mac?
- **Decision**: The Gradle property `csuporka.localHost` replaces the host of the `local` environment; Xcode builds pass `CSUPORKA_LOCAL_HOST` from `Config.xcconfig`. Empty or missing means the platform's default. An Android phone uses `localhost` with `adb reverse tcp:8080 tcp:8080`; an iPhone uses the Mac's Bonjour name, such as `my-mac.local`.
- **Alternatives**: No device support for now; `localhost` with `adb reverse` for the emulator too, an extra command before every session.
- **Why**: The chunk lists the device as in scope.
- **Depends on**: D6

### D8: Mapping responses

- **Question**: How does a response become a `Result`?
- **Decision**:
  - 2xx: the body read as the expected contract type, or no data for an empty body. A body the app cannot read is `Unexpected`.
  - Any other status whose body reads as the contract's `ProblemDto`: the error code alone decides, by the table in `DataError`'s KDoc. `VALIDATION_FAILED` without field errors breaks the contract and is `Unexpected`.
  - Any other body, an unknown code or a problem with a missing field included: 5xx is `Server`, everything else is `Unexpected`. A 401 that is not a readable problem is `Unexpected`, so it never looks like an ended session.
- **Alternatives**: Mapping by HTTP status, which cannot tell `DAY_ALREADY_PLANNED` from `LIMIT_REACHED`; reading only the `code` field from an incomplete problem.
- **Why**: It follows `specs/contract/api-errors` and the strict reading in `specs/contract/contract-serialization`.
- **Depends on**: none

### D9: Mapping failures without a response

- **Question**: Which error does a request without a response give?
- **Decision**: Any of the timeouts, including the operating system's own, is `Timeout`. Any other network failure, such as no network, an unknown or unreachable host, a dropped connection or a failed TLS handshake, is `NoConnection`. Any other exception is `Unexpected`. Cancellation is passed on, never turned into an error.
- **Alternatives**: `Unexpected` for TLS failures and dropped connections.
- **Why**: To the user these are all "the server can't be reached", and trying again is the right advice.
- **Depends on**: D4

### D10: Shape of the client

- **Question**: What do the connect chunks call?
- **Decision**: A class `ApiClient` in the new package `.network`, with `get`, `post`, `put` and `delete`. Each takes a path from the contract's path objects and returns `Result<T, DataError>`. The path is always appended to the base URL, so a call cannot reach another host. Koin provides it from `networkModule`.
- **Alternatives**: Extension functions on `HttpClient`, as in the `kmp-error-handling` skill, whose names clash with Ktor's own `get` and `post`.
- **Why**: One narrow entry point; `app-auth-connect` adds the tokens beneath it.
- **Depends on**: D8, D9

### D11: Plain HTTP

- **Question**: Where is unencrypted HTTP allowed?
- **Decision**: Android: only in debug builds, and only to `10.0.2.2`, `localhost` and `.local` names, through a network security config in `androidApp/src/debug`. iOS: `NSAllowsLocalNetworking` in `Info.plist`, which covers local names only and applies to every build.
- **Alternatives**: Allowing all plain HTTP in debug builds; a separate iOS plist per configuration.
- **Why**: The smallest opening that works. On iOS it opens nothing on the internet.
- **Depends on**: D6, D7

### D12: Tests

- **Question**: What is tested, and at which level?
- **Decision**: `MockEngine` tests in `commonTest` for requests, responses and failures; platform tests for each platform's exceptions; unit tests for the base URLs; the Koin test covers the new module. By hand, once per platform: the real engine reaches a local backend, and a `POST` whose connection drops arrives exactly once.
- **Alternatives**: An automated test with a local socket server on both platforms.
- **Why**: The chunk asks for `MockEngine` only, but it cannot show what the real engines do.
- **Depends on**: D5, D8, D9

## Facts

- The latest stable Ktor is 3.6.3. Source: `https://repo1.maven.org/maven2/io/ktor/ktor-client-core/maven-metadata.xml`, read 2026-12-29. Its Kotlin version is not stated on the release page; task 1.1 proves that it works with Kotlin 2.5.0.
- The Darwin engine supports the request and socket timeouts, not the connect timeout. Source: `https://ktor.io/docs/client-timeout.html`.
- `URLSession` retries on its own only when the request is idempotent. Source: Apple QA1941, `https://developer.apple.com/library/archive/qa/qa1941/_index.html`, found through a search summary; task 4.3 checks it.
- The local backend listens on `http://localhost:8080`, and `GET /actuator/health` answers without a token. Source: `backend/README.md`.
- The Android app has no `INTERNET` permission yet. Source: `mobile/androidApp/src/main/AndroidManifest.xml`.
- `DataError` has a case for every contract error code. Source: `mobile/shared/src/commonMain/kotlin/com/prekogdevs/csuporka/mobile/domain/result/DataError.kt`.

## Out of scope

- Access token, refresh, token storage, logout: `app-auth-connect`.
- Data sources and DTO mapping: the `app-*-connect` chunks.
- User-facing error messages: the first UI chunk that shows an error (`app-scaffolding-domain`, "Out of scope").
- Reloading the plan after a rejected date: `app-planner-connect`.
- The staging and production domains: `infra-vps`.

## Deferred

- The real staging and production base URLs: in chunk `infra-vps`.
