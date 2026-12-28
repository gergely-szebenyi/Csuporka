# Csuporka — Breakdown Interview Log

## Phase 0 — Existing context (2026-12-05)
- Folder contains only a copy of the project-breakdown skill. No application code.
- **Existing foundations:** none — greenfield.
- Source: project brief supplied by the user (meal planner for households).

## Fixed by the brief
- Backend: Kotlin Spring Boot, self-hosted on a custom VPS (no cloud host).
- Mobile: Kotlin + Compose Multiplatform.
- DB: PostgreSQL on Supabase (DB only; no Supabase Auth).
- Auth: custom JWT on backend, 15-min access / 30-day refresh tokens; Google + Apple sign-in only; register/login/logout only.
- No offline caching, no real-time sync; data reloads on deliberate refresh.

## Phase 1 — Areas & scope
- Platforms: **Android + iOS** via one shared Compose Multiplatform app.
- Reminders: **server push via FCM** (APNs through FCM). Backend needs a scheduler + push sender; clients need push registration.
- Ownership: a user without a household owns their own data. On joining a household, the user's recipes are **merged** into the household collection; all members access the merged recipes. **Leaving a household is not possible** (out of scope).
- Shopping list: **stored list with check-off** (persisted), not just a computed view.
- Plan on join: **household shares one plan** (all members see/edit one planner; shopping list therefore also household-level).
- Environments: **staging + production** on the VPS.
- Designs: an old design exists, usable only as loose inspiration; the design system chunk defines a new visual language.

## Phase 2 — Stack
- API contract: **shared Kotlin Multiplatform module in a monorepo** (backend + app in one repo). Reason: all-Kotlin stack, compiler-checked contract, no YAML/codegen to maintain. Alternative considered: OpenAPI spec + codegen.
- Client architecture: one shared CMP module (UI + logic) for Android + iOS; thin platform shells for native SDKs (Google/Apple sign-in, FCM, camera/QR).
- Deployment: **manual deploy script** (no automated CD). Folds into the infrastructure chunk.
- Store release (TestFlight / Play signing, listings): **out of scope** for this plan.
- Account deletion: **in scope** (App Store requirement).

## Phase 3 — Foundations (derived)
- Every codebase: scaffolding incl. small CI (build + test) — no separate CI/CD chunk.
- Backend: DB/migrations in scaffolding; auth chunk (Google/Apple ID-token verification + JWT); scheduler + FCM sender in notifications chunk.
- App: scaffolding with bottom-nav shell, design system, fake API layer, auth client (native Google/Apple sign-in), push handling.
- Ownership model: every user always belongs to exactly one household; a solo user has an implicit personal household. Data (recipes, plan, shopping list) is owned by the household. Joining = moving the user and merging data into the target household. Defined in be-auth, made user-visible and merge implemented in be-households.

## Phase 4 — Graph
- Draft: 20 chunks, 7 waves. Critical path contract → be-auth → be-recipes → be-planner → be-shopping → be-households → app-integration.
- Judgment calls accepted: implicit personal household (be-auth); contract chunk owns monorepo root; variety chips folded into recipes (categories) + planner; recipe collection owned by app-recipes, linked from profile; console setup (Firebase, Google, Apple) as open questions.
- **Approved by user** (approval gates 1 and 2 combined).
- User asked why infra-vps is early; explained it is backend VPS deployment, earliest-start not deadline. **Kept as is.**

## Phase 5–6 — Files
- Wrote 20 chunk files, OVERVIEW.md, graph.html (2026-12-05).

## Revision — 2026-12-06: repo layout
- User wants to develop the backend in IntelliJ IDEA and the mobile apps in Android Studio.
- Changed from one multi-module Gradle build to **three separate Gradle builds in one repo**: `contract/`, `backend/`, `mobile/`. `backend/` and `mobile/` include `contract/` as a composite build (`includeBuild("../contract")`). One shared version catalog at `gradle/libs.versions.toml`.
- Monorepo and shared-Kotlin contract decisions unchanged. Updated OVERVIEW, chunks 01–03 and graph.json.

## Revision — 2026-12-17: no fake API, per-feature UI and connect chunks, be-common
- Trigger: bootcamp example `cardigan-specs` branch `06-plan-change`. The user agreed (2026-12-17) to adopt its structure: no fake API layer; each app feature gets a UI chunk (screens, ViewModels, repository interface, tested with test doubles) and a connect chunk (real data source on the shared contract types, verified against a backend); a `be-common` chunk so backend features run in parallel.
- Kept on purpose: the shared KMP contract (Cardigan moved to code-first OpenAPI because its web client is React; Csuporka has only Kotlin clients) and the early `infra-vps` (Apple sign-in and push want a reachable staging backend).
- Removed: `app-fake-api`, `app-integration`.
- Existing foundations since the first plan: the five domain specs in `openspec/specs/contract/` (core-domain-model, archived 2026-12-17); `backend/` skeleton (single module, Spring Data JDBC, to be migrated by `be-scaffolding` to the modular monolith of backend/CLAUDE.md); `mobile/` template (aligned by `app-scaffolding`).
- Backend target layout (backend/CLAUDE.md): modular monolith, `:common` shared kernel, one module per capability with its own Postgres schema and its own Flyway migrations. This lowers the migration-numbering risk for parallel chunks; the convention is still settled in `be-common`.
- Decision: the app's own domain models (Recipe, plan days, shopping items, Household, User, category and unit keys) live in `app-scaffolding`, built from the domain specs. UI chunks depend only on `app-design-system`, not on `contract`; connect chunks map contract types to domain models.
- Decision: end-to-end verification on staging moves to a small closing chunk `app-staging-check` (S), after every connect chunk. Connect chunks are verified against a local backend.
- Decision: `app-auth-connect` depends on `infra-vps` and is verified on staging (Apple sign-in on Android is a web flow that needs a public HTTPS callback).
- Decision: the app feature chunks are renamed with a `-ui` suffix and paired with `-connect` chunks. Old → new: `app-auth` → `app-auth-ui`, `app-recipes` → `app-recipes-ui`, `app-planner` → `app-planner-ui`, `app-assign` → `app-assign-ui`, `app-shopping` → `app-shopping-ui`, `app-household` → `app-household-ui`, `app-notifications` → `app-notifications-ui`. The archived core-domain-model decisions.md keeps the old names.
- Draft (2026-12-17): 27 chunks, 8 waves, `--check` clean. Critical path `contract` → `be-common` → `be-recipes` → `be-planner` → `be-shopping` → `be-households` → `app-household-connect` → `app-staging-check`. Judgment calls in the draft: separate `app-api-client` (S, on contract types, tested with MockEngine, no backend edge); `be-common` owns the users and households tables, so `be-auth` drops from L to M; `be-households` also depends on `be-auth` (account deletion revokes refresh tokens); native sign-in SDKs in `app-auth-ui` and FCM in `app-notifications-ui` (both verifiable without our backend); `app-planner-connect` covers assign and random generation and depends on `app-recipes-connect` (the picker needs real recipes). Awaiting approval.
- **Approved by user** (2026-12-17).
- Files: rewrote the 27 chunk files (old 06 `app-fake-api` and 20 `app-integration` removed, others renumbered), OVERVIEW.md (areas, existing foundations, structural approach, waves, index, global open questions), graph.html. `mobile/AGENTS.md` §5 updated to drop the fake API. Chunk files now point to the archived `openspec/changes/archive/2026-12-17-core-domain-model/decisions.md`.

## Revision — 2026-12-28: infra-vps moved to the end
- User decision: VPS infrastructure and manual deployment can wait until the very end, when the app is finished.
- `infra-vps` now depends on the four last connect chunks and unlocks `app-staging-check`, which depends only on it. `app-auth-connect` no longer depends on `infra-vps`. This replaces the 2026-12-17 decisions to keep `infra-vps` early and to verify `app-auth-connect` on staging.
- Consequence: `app-auth-connect` is verified against a local backend; Apple sign-in on Android (public HTTPS callback) is first verified in `app-staging-check`.
- 27 chunks, 9 waves. `infra-vps` is now chunk file 26; the old 08–26 moved down by one.
