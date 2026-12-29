# Tasks

## 1. Dependencies

- [x] 1.1 Add Ktor 3.6.3 and `kotlinx-coroutines-test`, in the coroutines version that `:shared` already resolves, to the shared catalog, and the artifacts of D2 to the source sets of `:shared`. Verify that `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` passes in `mobile/`. If Ktor does not fit Kotlin 2.5.0, stop and ask.

## 2. Base URL

- [x] 2.1 Add `csuporka.localHost` to `generateBuildEnvironment`, then `BaseUrl.kt`, `defaultLocalHost` and `BaseUrlTest` (design, "Base URL"). Verify that `BaseUrlTest` passes on the Android host and the iOS simulator, that a build with `-Pcsuporka.localHost=my-mac.local` generates that host, and that `-Pcsuporka.localHost=http://x` fails with a clear message.
- [x] 2.2 Pass `CSUPORKA_LOCAL_HOST` from `Config.xcconfig` through the Xcode build phase, and describe both settings and the phone setup in `mobile/README.md` (D7). Verify that `xcodebuild … CSUPORKA_LOCAL_HOST=my-mac.local build` generates that host, and that a build without it generates an empty one.

## 3. Client

- [x] 3.1 Add `ErrorMapping.kt`, `PlatformNetwork` with its actuals, and `PlatformNetworkTest` for both platforms (design, "Response mapping", "Exception mapping"). Verify that the tests pass on the Android host and the iOS simulator, and that the `when` over `ErrorCode` has no `else`.
- [x] 3.2 Add `HttpClientFactory.kt`, `ApiClient.kt` and `ApiClientTest` (design, "HttpClient", "ApiClient", "Tests"). Verify that the tests pass on both platforms, and that each scenario of `specs/mobile/app-networking` about responses, redirects, timeouts and cancellation has a test.
- [x] 3.3 Add `networkModule` to `appModules` and extend `KoinModulesTest`. Verify that the test passes on both platforms.

## 4. Platform shells

- [x] 4.1 Add the `INTERNET` permission and the debug network security config on Android, and `NSAllowsLocalNetworking` on iOS (design, "Platform shells"). Verify that the merged debug manifest has the config and the merged release manifest does not, and that the built iOS app's `Info.plist` has the key.
- [x] 4.2 With the local backend running, call `GET /actuator/health` through `ApiClient` from temporary code on the Android emulator and the iOS simulator. Verify a response on both, `NoConnection` on both once the backend is stopped, and a blocked call to `http://example.com` on both. Remove the temporary code; `git diff` shows none of it.
- [x] 4.3 Run a throwaway script outside the repository that accepts a connection on port 8080, reads the request, counts it and closes the connection without answering. Send one `POST` from temporary code on the emulator and the simulator, once on a fresh connection and once on a reused one. Verify that each `POST` arrives exactly once (`specs/contract/api-conventions`, "Creates are not resent automatically"). If not, stop and ask. Remove the temporary code.

## 5. Project docs

- [x] 5.1 Update `mobile/AGENTS.md` (§3 "Decided in `app-api-client`" and "Current state", §7 the new property), `docs/breakdown/OVERVIEW.md` (existing foundations), `05-app-api-client.md` (answered questions) and `26-infra-vps.md` (replace the `.invalid` base URLs; no `Retry-After: 0` from the proxy). Verify that every path and decision they name exists.

## 6. Final checks

- [x] 6.1 Verify that `./gradlew build` passes in `mobile/`, that the app launches on the Android emulator and the iOS simulator, and that `openspec validate app-api-client --strict` passes.
- [ ] 6.2 After the user approves the commits and the push, verify with `gh run view` that the mobile workflow's `android` and `ios` jobs pass.

## Workflow follow-up

- Archive the change and sync `mobile/app-networking` and `contract/api-conventions` into the main specs after the user's review.
