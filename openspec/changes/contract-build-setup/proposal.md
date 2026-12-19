# Proposal

## Why

`backend/` and `mobile/` are planned to share their request and response types through a `contract/` build that they include from source, but that build does not exist yet. Its scaffolding chunks, `be-scaffolding` and `app-scaffolding`, need a `contract/` folder and the shared version catalog before they can wire it in, so this slice of the `contract` chunk comes first.

## What Changes

- Add `contract/` as a standalone, single-project Kotlin Multiplatform Gradle build with JVM and iOS (`iosArm64`, `iosSimulatorArm64`) targets, coordinates `com.prekogdevs.csuporka:contract`, and no source code yet (D1, D4, D5).
- Compile with Kotlin 2.5.0 on JDK 21, emitting JVM bytecode 11, with explicit API mode and warnings treated as errors (D2, D3, D9). Gradle wrapper 9.9.3 and `gradle.properties` as in `mobile/` (D15).
- Add the shared version catalog `gradle/libs.versions.toml` at the repo root, holding only what `contract/` needs (D12).
- Extend the root `.gitignore` with common Gradle, IDE and OS rules (D11), and add an English root `README.md` describing the three builds and which IDE opens which folder (D13).
- Add `contract/AGENTS.md` and `contract/CLAUDE.md` with the rules that hold after this change (D14).
- Add a GitHub Actions workflow that builds the JVM side of `contract/` on Linux when the contract, the catalog or the workflow changes (D7, D8).
- Check once, by hand and without committing, that `backend/` and `mobile/` can include the build and resolve it, including the Android variant of `mobile/shared` (D6).

No tests, types or endpoints are added (D10). Nothing is breaking: no build depends on `contract/` yet.

## Capabilities

### New Capabilities

- `contract/contract-build`: how the shared contract is built, which platforms it serves, how the other builds consume it, and which checks guard it.

### Modified Capabilities

None.

## Shared Specs

This change adds, implements and depends on no `specs/contract/` requirement. The domain and API specs (`domain-*`, `api-conventions`, `api-errors`, `api-auth-tokens`) describe behavior that the contract types of the next `contract` change will carry.

## Impact

- **New files**: `contract/` (settings, build script, `gradle.properties`, Gradle wrapper, `AGENTS.md`, `CLAUDE.md`), `gradle/libs.versions.toml`, `README.md`, `.github/workflows/contract.yml`.
- **Changed files**: the root `.gitignore`.
- **Other builds**: `backend/` and `mobile/` stay unchanged; the inclusion check is reverted. Their move to the shared catalog and the permanent `includeBuild` belong to `be-scaffolding` and `app-scaffolding`.
- **External systems**: GitHub Actions runs the new workflow on pushes that touch the contract.
