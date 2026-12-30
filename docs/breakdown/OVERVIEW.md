# Csuporka — Project Breakdown

> Initial plan created with Project Breakdown v2 on 2026-12-05, revised 2026-12-17 (no fake API layer, per-feature UI and connect chunks, `be-common`) and 2026-12-28 (`infra-vps` moved to the end). This is starting context for the chunk sessions, not a living spec. Each chunk session produces its own detailed documents.

## Vision
Csuporka is a meal planning app for households on Android and iOS. Users plan one recipe per day in a rolling 7-day planner, keep a varied diet with category chips (főzelék, meat, fish, rice, potato, pasta), save their own recipes (a link can go in the description), generate a shopping list and share everything with their household, which others join by scanning a QR code. A daily push reminder nudges users when the current week has unplanned days.

## Scope of the first version
**In:** Google and Apple sign-in (register, login, logout) with JWT refresh tokens; weekly planner home screen (today at top, indefinite back-scroll, one week ahead); variety chips; recipes with optional description (which may hold a link), ingredients and categories; assign a recipe to N consecutive days; random plan generation from the household's recipes; stored shopping list with check-off and manual items; bottom navigation (Shopping, Csupor, Profile); profile, household creation, QR invites and joining with merge of recipes, plan and shopping list; household recipe collection; notification preferences and server-sent reminders (default 10:00); account deletion.
**Out:** email verification, forgot password, other sign-in methods, leaving a household, offline caching, real-time sync, extracting data from recipe links, automated CD, App Store / Play Store release and signing.

## Tech stack
| Area | Choice | Why (main reason) | Alternatives considered |
|---|---|---|---|
| Backend | Kotlin Spring Boot | Fixed by brief | — |
| Mobile | Kotlin + Compose Multiplatform, Android + iOS, one shared module | Fixed by brief; one set of feature chunks for both platforms | Android only; + desktop/web |
| API contract | Shared Kotlin Multiplatform build in a monorepo, included by backend and mobile as a Gradle composite build | All-Kotlin stack, compiler-checked contract, nothing to generate | OpenAPI spec + codegen |
| Database | PostgreSQL on Supabase (DB only) | Fixed by brief | — |
| Auth | Custom JWT on backend: 15-min access, 30-day refresh; Google + Apple | Fixed by brief | Supabase Auth (excluded) |
| Push | Server-side reminders via FCM (APNs through FCM) | No offline data on device to check plan completeness | Local notifications |
| Hosting | Custom VPS, staging + production, manual deploy script | Brief + user choice | Automated CD; production only |

## Areas
| Area | What it covers | Chunks |
|---|---|---|
| API Contract | Repo layout and shared Kotlin contract build | `contract` |
| Backend | Spring Boot service: common foundation, auth, recipes, planner, shopping, reminders, households | `be-scaffolding`, `be-common`, `be-auth`, `be-recipes`, `be-planner`, `be-notifications`, `be-shopping`, `be-households` |
| Mobile app | Compose Multiplatform app for Android + iOS | `app-scaffolding`, `app-api-client`, `app-design-system`, `app-auth-ui`, `app-household-ui`, `app-notifications-ui`, `app-planner-ui`, `app-recipes-ui`, `app-shopping-ui`, `app-assign-ui`, `app-auth-connect`, `app-recipes-connect`, `app-notifications-connect`, `app-planner-connect`, `app-shopping-connect`, `app-household-connect`, `app-staging-check` |
| Infrastructure | VPS, staging/prod, Supabase DBs, manual deploy | `infra-vps` |

## Existing foundations
- Domain specs in `openspec/specs/contract/`: `domain-user`, `domain-household`, `domain-recipe`, `domain-plan`, `domain-shopping-list` (change `core-domain-model`, archived 2026-12-17).
- `backend/`: Spring Boot build with `:app` and `:common` on Spring Data JPA, convention plugins in `build-logic/`, the shared catalog and the contract wired in, and CI (change `be-scaffolding-build`); profiles `local`/`staging`/`prod`, a local PostgreSQL 17 in `backend/compose.yaml`, Flyway at startup with no migration yet, a public `/actuator/health` liveness check, JSON logs on the servers, and a Testcontainers test setup in `:common`'s test fixtures (change `be-scaffolding-database`); a container image `csuporka-backend` from `backend/Dockerfile`, checked in CI by starting it against a throwaway PostgreSQL (change `be-scaffolding-container`). These three changes complete `be-scaffolding`; `backend/CLAUDE.md` describes the build and `backend/README.md` how to run it.
- `mobile/`: the Compose Multiplatform template aligned with this plan by `app-scaffolding-build`: Gradle project `Csuporka-mobile` with `:shared` and `:androidApp`, the shared catalog, the contract from source, minimum Android 9 and iOS 17.0, CI for both platforms; rules in `mobile/CLAUDE.md`. The navigation shell from `app-scaffolding-shell`: the tabs Bevásárlás, Tervező and Profil with placeholder screens, Koin, the build environment `csuporka.environment`, Hungarian string resources, and UI tests on the iOS simulator and an Android emulator in CI. The domain code from `app-scaffolding-domain`: the app's `Result` and `DataError`, the domain models, the recipe check through the contract's validator, and the Hungarian category and unit labels. The design system from `app-design-system`: the Figma tokens as `CsuporkaTheme` in light and dark, the fonts, the icons and illustrations, the shared components with previews, and the Figma Bottom Nav and Nav Rail over the paper background. The HTTP pipeline from `app-api-client`: `ApiClient` on Ktor, the mapping of every failure onto `DataError`, the timeouts, and the base URL per environment. The first feature from `app-recipes-ui`: the recipe collection with search, a recipe's details with links and deleting, opened from the Profil tab, on 14 sample recipes in memory until `app-recipes-connect`; and `AppPage`, the frame of every feature screen. The form for new and existing recipes from `app-recipes-form`. The sheet for choosing a recipe from `app-recipes-picker`, which `app-assign-ui` will open. The planner of the coming seven days from `app-planner-week`, on a sample week in memory until `app-planner-connect`.
- Designs: the Figma file named in `mobile/CLAUDE.md`. An old UI design exists and may be used as loose inspiration only.

## Structural approach
- No fake API layer. Each app feature is built in two chunks: a UI chunk (`app-*-ui`: screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles) and a connect chunk (`app-*-connect`: the real data source on the contract types, verified against a local backend). Every connect chunk after sign-in depends on `app-auth-connect`, because protected endpoints need a real session.
- `app-scaffolding` owns the app's core domain models, so UI chunks don't wait for `contract` and don't define shared models twice. `app-api-client` is the Ktor pipeline on the contract types.
- `be-common` owns the users and households tables, JWT verification and the current-user principal, so `be-auth` and `be-recipes` run in parallel.
- `infra-vps` comes at the very end, once the app is finished: every connect chunk is verified against a local backend, then `infra-vps` sets up the servers and `app-staging-check` runs every flow on staging. Apple sign-in on Android needs a public HTTPS callback, so it is first verified in `app-staging-check`.
- Monorepo of three separate Gradle builds: `contract/` (shared KMP contract, JVM + iOS targets; Android uses the JVM variant), `backend/` (Spring Boot, opened in IntelliJ IDEA) and `mobile/` (Compose Multiplatform, opened in Android Studio). There is no single root build: `backend/` and `mobile/` each pull in `contract/` from source with `includeBuild("../contract")`, so a contract change is compile-checked on both sides. Library versions live in one shared catalog at `gradle/libs.versions.toml`, which every build imports. Code packages share the base `com.prekogdevs.csuporka` with one sub-package per build: `.contract`, `.backend`, `.mobile`. The Android applicationId and iOS bundle ID are `com.prekogdevs.csuporka` (store identity, fixed after first release). `contract` creates the repo layout and the shared catalog; `be-scaffolding` and `app-scaffolding` run in parallel and each create only their own build.
- Ownership model: every user always belongs to exactly one household (an implicit personal household when solo). Recipes, the plan and the shopping list are owned by the household. Joining moves the user and merges data into the target household; leaving is not possible.
- CI (build + test) lives in each scaffolding chunk; deployment is a manual script in `infra-vps`.
- No offline caching or real-time sync: every screen fetches from the backend and reloads on deliberate refresh.
- Shared domain rules (identity, ownership, field limits, planning window, deletion, concurrent changes) live in `openspec/specs/contract/domain-user`, `domain-household`, `domain-recipe`, `domain-plan` and `domain-shopping-list`. Every chunk builds on them and refers to them instead of restating them.

## Waves
| Wave | Chunks (parallelizable) |
|---|---|
| 1 | `contract` (API Contract, M), `be-scaffolding` (Backend, M), `app-scaffolding` (Mobile app, M) |
| 2 | `be-common` (Backend, M), `app-api-client` (Mobile app, S), `app-design-system` (Mobile app, M) |
| 3 | `be-auth` (Backend, M), `be-recipes` (Backend, M), `app-auth-ui` (Mobile app, M), `app-household-ui` (Mobile app, L), `app-notifications-ui` (Mobile app, M), `app-planner-ui` (Mobile app, L), `app-recipes-ui` (Mobile app, M), `app-shopping-ui` (Mobile app, M) |
| 4 | `be-planner` (Backend, M), `app-assign-ui` (Mobile app, M), `app-auth-connect` (Mobile app, M) |
| 5 | `be-notifications` (Backend, M), `be-shopping` (Backend, M), `app-recipes-connect` (Mobile app, S) |
| 6 | `be-households` (Backend, M), `app-notifications-connect` (Mobile app, S), `app-planner-connect` (Mobile app, M), `app-shopping-connect` (Mobile app, S) |
| 7 | `app-household-connect` (Mobile app, M) |
| 8 | `infra-vps` (Infrastructure, M) |
| 9 | `app-staging-check` (Mobile app, S) |

**Critical path:** `contract` → `be-common` → `be-recipes` → `be-planner` → `be-shopping` → `be-households` → `app-household-connect` → `infra-vps` → `app-staging-check`. The backend chain is still the bottleneck; the app UI chunks can all start in wave 3 and finish long before their connect chunks are unblocked.

## Chunk index
| # | Chunk | Area | Size | Wave | Depends on | Unlocks |
|---|---|---|---|---|---|---|
| 01 | [Repo layout & shared API contract](chunks/01-contract.md) | API Contract | M | 1 | — | `be-common`, `app-api-client` |
| 02 | [Backend scaffolding & architecture](chunks/02-be-scaffolding.md) | Backend | M | 1 | — | `be-common` |
| 03 | [App scaffolding & navigation shell](chunks/03-app-scaffolding.md) | Mobile app | M | 1 | — | `app-api-client`, `app-design-system` |
| 04 | [Backend common foundation](chunks/04-be-common.md) | Backend | M | 2 | `contract`, `be-scaffolding` | `be-auth`, `be-recipes` |
| 05 | [App HTTP client foundation](chunks/05-app-api-client.md) | Mobile app | S | 2 | `contract`, `app-scaffolding` | `app-auth-connect` |
| 06 | [App design system & theme](chunks/06-app-design-system.md) | Mobile app | M | 2 | `app-scaffolding` | `app-auth-ui`, `app-household-ui`, `app-notifications-ui`, `app-planner-ui`, `app-recipes-ui`, `app-shopping-ui` |
| 07 | [Backend sign-in & tokens](chunks/07-be-auth.md) | Backend | M | 3 | `be-common` | `app-auth-connect`, `be-households` |
| 08 | [Backend recipes](chunks/08-be-recipes.md) | Backend | M | 3 | `be-common` | `be-planner`, `app-recipes-connect` |
| 09 | [App sign-in UI & native SDKs](chunks/09-app-auth-ui.md) | Mobile app | M | 3 | `app-design-system` | `app-auth-connect` |
| 10 | [App profile, household & account UI](chunks/10-app-household-ui.md) | Mobile app | L | 3 | `app-design-system` | `app-household-connect` |
| 11 | [App push notifications & preferences UI](chunks/11-app-notifications-ui.md) | Mobile app | M | 3 | `app-design-system` | `app-notifications-connect` |
| 12 | [App weekly planner UI](chunks/12-app-planner-ui.md) | Mobile app | L | 3 | `app-design-system` | `app-assign-ui` |
| 13 | [App recipe collection UI](chunks/13-app-recipes-ui.md) | Mobile app | M | 3 | `app-design-system` | `app-assign-ui`, `app-recipes-connect` |
| 14 | [App shopping list UI](chunks/14-app-shopping-ui.md) | Mobile app | M | 3 | `app-design-system` | `app-shopping-connect` |
| 15 | [Backend weekly planner](chunks/15-be-planner.md) | Backend | M | 4 | `be-recipes` | `be-notifications`, `be-shopping`, `app-planner-connect` |
| 16 | [App assign recipe to days UI](chunks/16-app-assign-ui.md) | Mobile app | M | 4 | `app-planner-ui`, `app-recipes-ui` | `app-planner-connect` |
| 17 | [App sign-in connect](chunks/17-app-auth-connect.md) | Mobile app | M | 4 | `app-auth-ui`, `app-api-client`, `be-auth` | `app-recipes-connect`, `app-notifications-connect`, `app-shopping-connect`, `app-household-connect` |
| 18 | [Backend reminders & push](chunks/18-be-notifications.md) | Backend | M | 5 | `be-planner` | `app-notifications-connect` |
| 19 | [Backend shopping list](chunks/19-be-shopping.md) | Backend | M | 5 | `be-planner` | `be-households`, `app-shopping-connect` |
| 20 | [App recipes connect](chunks/20-app-recipes-connect.md) | Mobile app | S | 5 | `app-auth-connect`, `app-recipes-ui`, `be-recipes` | `app-planner-connect` |
| 21 | [Backend households, invites & account deletion](chunks/21-be-households.md) | Backend | M | 6 | `be-shopping`, `be-auth` | `app-household-connect` |
| 22 | [App notifications connect](chunks/22-app-notifications-connect.md) | Mobile app | S | 6 | `app-auth-connect`, `app-notifications-ui`, `be-notifications` | `infra-vps` |
| 23 | [App planner connect](chunks/23-app-planner-connect.md) | Mobile app | M | 6 | `app-recipes-connect`, `app-assign-ui`, `be-planner` | `infra-vps` |
| 24 | [App shopping list connect](chunks/24-app-shopping-connect.md) | Mobile app | S | 6 | `app-auth-connect`, `app-shopping-ui`, `be-shopping` | `infra-vps` |
| 25 | [App household connect](chunks/25-app-household-connect.md) | Mobile app | M | 7 | `app-auth-connect`, `app-household-ui`, `be-households` | `infra-vps` |
| 26 | [VPS infrastructure & manual deployment](chunks/26-infra-vps.md) | Infrastructure | M | 8 | `app-planner-connect`, `app-shopping-connect`, `app-household-connect`, `app-notifications-connect` | `app-staging-check` |
| 27 | [End-to-end check on staging](chunks/27-app-staging-check.md) | Mobile app | S | 9 | `infra-vps` | — |

## Global open questions
- Developer console setup and ownership: Google Cloud OAuth client IDs, Apple Services ID/keys, Firebase project, APNs key (affects `be-auth`, `app-auth-ui`, `app-auth-connect`, `be-notifications`, `app-notifications-ui`).
- ~~Timezone basis for "today" and the 7-day window~~ Answered: Europe/Budapest, window today … today + 6 (`openspec/specs/contract/domain-plan`, "Today is decided in Budapest time").
- ~~Whether variety chips are computed on the client or the server~~ Answered: on the client (`app-planner-week` D9).
- ~~Plan merge rule when a joining user's household and the target household both have meals on the same days~~ Answered: the target household's recipe stays (Figma 6.6, `app-household-ui` D8).
- ~~Date range covered by the shopping list and regeneration semantics~~ Answered: today … today + 6, brought up to date at each load (`app-shopping-ui` D2, D3).
- ~~Localization: Hungarian, English or both~~ Answered: Hungarian only, from Compose string resources so a translation can be added later (`app-scaffolding-build` D4).
- Migration numbering and schema naming for parallel backend chunks (`be-auth`, `be-recipes` in wave 3): settled in `be-common` (`be-common-users` D3, D4: one schema per module, timestamp versions in `db/migration/<module>/`).
- ~~Error code catalogue~~ Answered: the general codes are in `openspec/specs/contract/api-errors`; feature chunks may add their own codes.

## Viewing the graph
Open `graph.html` in a browser. Regenerate after editing `graph.json`:
`python3 project-breakdown/scripts/build_graph.py docs/breakdown/graph.json`

## Starting a chunk session
Use this prompt to begin work on a chunk in a fresh session:

    We're starting chunk `<id>` from docs/breakdown/chunks/<NN-id>.md.
    Read docs/breakdown/OVERVIEW.md for the project context and that chunk file
    for scope, dependencies and open questions. Check that every chunk it depends
    on is complete, and read what they provide. Then interview me about the open
    questions and edge cases for this chunk before planning the implementation.
    Stay within the chunk's scope; anything outside it belongs to another chunk.
