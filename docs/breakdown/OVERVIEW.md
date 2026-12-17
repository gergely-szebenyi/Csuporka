# Csuporka — Project Breakdown

> Initial plan created with Project Breakdown v2 on 2026-12-05. This is starting context for the chunk sessions, not a living spec. Each chunk session produces its own detailed documents.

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
| Backend | Spring Boot service: auth, recipes, planner, shopping, reminders, households | `be-scaffolding`, `be-auth`, `be-recipes`, `be-planner`, `be-shopping`, `be-notifications`, `be-households` |
| Mobile app | Compose Multiplatform app for Android + iOS | `app-scaffolding`, `app-design-system`, `app-fake-api`, `app-auth`, `app-recipes`, `app-planner`, `app-shopping`, `app-household`, `app-notifications`, `app-assign`, `app-integration` |
| Infrastructure | VPS, staging/prod, Supabase DBs, manual deploy | `infra-vps` |

## Existing foundations
None — greenfield. An old UI design exists and may be used as loose inspiration only.

## Structural approach
- Clients develop against a fake API layer built from the contract and connect to the real backend in a final integration chunk (`app-integration`).
- Monorepo of three separate Gradle builds: `contract/` (shared KMP contract, JVM + iOS targets; Android uses the JVM variant), `backend/` (Spring Boot, opened in IntelliJ IDEA) and `mobile/` (Compose Multiplatform, opened in Android Studio). There is no single root build: `backend/` and `mobile/` each pull in `contract/` from source with `includeBuild("../contract")`, so a contract change is compile-checked on both sides. Library versions live in one shared catalog at `gradle/libs.versions.toml`, which every build imports. Code packages share the base `com.prekogdevs.csuporka` with one sub-package per build: `.contract`, `.backend`, `.mobile`. The Android applicationId and iOS bundle ID are `com.prekogdevs.csuporka` (store identity, fixed after first release). `contract` creates the repo layout and the shared catalog; `be-scaffolding` and `app-scaffolding` run in parallel and each create only their own build.
- Ownership model: every user always belongs to exactly one household (an implicit personal household when solo). Recipes, the plan and the shopping list are owned by the household. Joining moves the user and merges data into the target household; leaving is not possible.
- CI (build + test) lives in each scaffolding chunk; deployment is a manual script in `infra-vps`.
- No offline caching or real-time sync: every screen fetches from the backend and reloads on deliberate refresh.
- Shared domain rules (identity, ownership, field limits, planning window, deletion, concurrent changes) live in `openspec/specs/contract/domain-user`, `domain-household`, `domain-recipe`, `domain-plan` and `domain-shopping-list`. Every chunk builds on them and refers to them instead of restating them.

## Waves
| Wave | Chunks (parallelizable) |
|---|---|
| 1 | `contract` (API Contract, M), `be-scaffolding` (Backend, M), `app-scaffolding` (Mobile app, M) |
| 2 | `be-auth` (Backend, L), `app-design-system` (Mobile app, M), `app-fake-api` (Mobile app, M), `infra-vps` (Infrastructure, M) |
| 3 | `be-recipes` (Backend, M), `app-auth` (Mobile app, L), `app-household` (Mobile app, L), `app-notifications` (Mobile app, M), `app-planner` (Mobile app, L), `app-recipes` (Mobile app, M), `app-shopping` (Mobile app, M) |
| 4 | `be-planner` (Backend, M), `app-assign` (Mobile app, M) |
| 5 | `be-notifications` (Backend, M), `be-shopping` (Backend, M) |
| 6 | `be-households` (Backend, M) |
| 7 | `app-integration` (Mobile app, L) |

**Critical path:** `contract` → `be-auth` → `be-recipes` → `be-planner` → `be-shopping` → `be-households` → `app-integration`. The backend chain is the bottleneck; all app feature chunks finish by wave 4 against the fake. `infra-vps` can be scheduled any time before `app-integration`.

## Chunk index
| # | Chunk | Area | Size | Wave | Depends on | Unlocks |
|---|---|---|---|---|---|---|
| 01 | [Repo layout & shared API contract](chunks/01-contract.md) | API Contract | M | 1 | — | `app-fake-api`, `be-auth` |
| 02 | [Backend scaffolding & architecture](chunks/02-be-scaffolding.md) | Backend | M | 1 | — | `be-auth`, `infra-vps` |
| 03 | [App scaffolding & navigation shell](chunks/03-app-scaffolding.md) | Mobile app | M | 1 | — | `app-design-system`, `app-fake-api` |
| 04 | [Backend authentication & user model](chunks/04-be-auth.md) | Backend | L | 2 | `contract`, `be-scaffolding` | `be-recipes` |
| 05 | [App design system & theme](chunks/05-app-design-system.md) | Mobile app | M | 2 | `app-scaffolding` | `app-auth`, `app-household`, `app-notifications`, `app-planner`, `app-recipes`, `app-shopping` |
| 06 | [App API layer & fake backend](chunks/06-app-fake-api.md) | Mobile app | M | 2 | `contract`, `app-scaffolding` | `app-auth`, `app-household`, `app-notifications`, `app-planner`, `app-recipes`, `app-shopping` |
| 07 | [VPS infrastructure & manual deployment](chunks/07-infra-vps.md) | Infrastructure | M | 2 | `be-scaffolding` | `app-integration` |
| 08 | [Backend recipes](chunks/08-be-recipes.md) | Backend | M | 3 | `be-auth` | `be-planner` |
| 09 | [App authentication (Google & Apple)](chunks/09-app-auth.md) | Mobile app | L | 3 | `app-fake-api`, `app-design-system` | `app-integration` |
| 10 | [App profile, household & account](chunks/10-app-household.md) | Mobile app | L | 3 | `app-fake-api`, `app-design-system` | `app-integration` |
| 11 | [App push notifications & preferences](chunks/11-app-notifications.md) | Mobile app | M | 3 | `app-fake-api`, `app-design-system` | `app-integration` |
| 12 | [App weekly planner home screen](chunks/12-app-planner.md) | Mobile app | L | 3 | `app-fake-api`, `app-design-system` | `app-assign` |
| 13 | [App recipe collection](chunks/13-app-recipes.md) | Mobile app | M | 3 | `app-fake-api`, `app-design-system` | `app-assign` |
| 14 | [App shopping list](chunks/14-app-shopping.md) | Mobile app | M | 3 | `app-fake-api`, `app-design-system` | `app-integration` |
| 15 | [Backend weekly planner](chunks/15-be-planner.md) | Backend | M | 4 | `be-recipes` | `be-notifications`, `be-shopping` |
| 16 | [App assign recipe to days](chunks/16-app-assign.md) | Mobile app | M | 4 | `app-planner`, `app-recipes` | `app-integration` |
| 17 | [Backend reminders & push](chunks/17-be-notifications.md) | Backend | M | 5 | `be-planner` | `app-integration` |
| 18 | [Backend shopping list](chunks/18-be-shopping.md) | Backend | M | 5 | `be-planner` | `be-households` |
| 19 | [Backend households, invites & account deletion](chunks/19-be-households.md) | Backend | M | 6 | `be-shopping` | `app-integration` |
| 20 | [App integration with real backend](chunks/20-app-integration.md) | Mobile app | L | 7 | `app-auth`, `app-assign`, `app-shopping`, `app-household`, `app-notifications`, `be-households`, `be-notifications`, `infra-vps` | — |

## Global open questions
- Developer console setup and ownership: Google Cloud OAuth client IDs, Apple Services ID/keys, Firebase project, APNs key (affects `be-auth`, `app-auth`, `be-notifications`, `app-notifications`).
- ~~Timezone basis for "today" and the 7-day window~~ Answered: Europe/Budapest, window today … today + 6 (`openspec/specs/contract/domain-plan`, "Today is decided in Budapest time").
- Whether variety chips are computed on the client or the server (`contract`, `be-planner`, `app-planner`).
- Plan merge rule when a joining user's household and the target household both have meals on the same days (`be-households`, `app-household`).
- Date range covered by the shopping list and regeneration semantics (`be-shopping`, `app-shopping`).
- Localization: Hungarian, English or both (`app-scaffolding`, `app-design-system`).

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
