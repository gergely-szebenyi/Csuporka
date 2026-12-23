# Csuporka

A meal-planning app for households, on Android and iOS, with a Kotlin Spring Boot backend.

## Repository layout

The repo holds three sibling Gradle builds. There is no root build: open and build each folder on
its own.

| Folder | What it is | Open it in |
|---|---|---|
| `contract/` | Shared Kotlin Multiplatform contract (JVM and iOS targets): the request and response types both sides use | IntelliJ IDEA |
| `backend/` | Spring Boot backend (Kotlin) | IntelliJ IDEA |
| `mobile/` | Compose Multiplatform app for Android and iOS | Android Studio (iOS app: `mobile/iosApp/` in Xcode) |

### How the builds fit together

- `backend/` and `mobile/` depend on the contract as `com.prekogdevs.csuporka:contract` and build
  it from source with `includeBuild("../contract")` in their `settings.gradle.kts`. A change to
  the contract is compiled into both sides at once, with no published version in between. When
  `backend/` or `mobile/` is open, the contract appears in the IDE and can be edited there.
  `backend/` is wired in; `mobile/` gets its `includeBuild` in the app scaffolding work.
- Library versions live in one shared version catalog, `gradle/libs.versions.toml`, which each
  build imports as `libs`. `contract/` and `backend/` do; `mobile/` moves its versions into it in
  its scaffolding work.

## Building

Each build has its own Gradle wrapper. For example, the contract:

```sh
cd contract
./gradlew build
```

The iOS targets need a Mac with Xcode.

The backend's tests and local database run in containers, so it also needs a container runtime.
How to set it up and run the backend locally: [backend/README.md](backend/README.md).

## Planning and rules

- `docs/breakdown/OVERVIEW.md`: the plan, split into chunks in `docs/breakdown/chunks/`.
- `docs/design/`: design material.
- `openspec/`: specs (`openspec/specs/`) and changes (`openspec/changes/`).
- Each build's rules for coding agents are in its own `AGENTS.md` and `CLAUDE.md`.
