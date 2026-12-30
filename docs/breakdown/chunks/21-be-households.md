# Backend households, invites & account deletion

| | |
|---|---|
| ID | `be-households` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 6 |
| Depends on | `be-shopping`, `be-auth` |
| Unlocks | `app-household-connect` |

## Goal
Create household, QR invite tokens, join with merge of recipes, plan and shopping list into the target household, household info for profile, account deletion with cleanup.

## In scope
- Create household (making the user's household explicit)
- QR invite tokens: generate, validate
- Join: move user and merge recipes, plan and shopping list into the target household
- Household info and members for profile
- Account deletion with cleanup of user data and tokens

## Out of scope
- Leaving a household (excluded)

## Builds on
- Users and households tables from `be-common`; refresh tokens from `be-auth` (revoked on account deletion); recipes, plan and shopping list tables (via the `be-shopping` chain)

## Provides
- Complete household lifecycle and account deletion

## Done when
- Integration tests: create, invite, join-with-merge (recipes, plan, list), account deletion

## Decisions from the breakdown
- Recipes merge on join; household shares one plan; no leaving
- Account deletion in scope (App Store)
- Only a user in their personal (solo) household can join another; a member of a multi-person household cannot (decided 2026-12-06 in design review). The join endpoint rejects it

## Open questions for the deep-dive session
- ~~Plan merge rule when both households have meals on the same day~~ The target household's recipe stays (Figma 6.6, `app-household-ui` D8)
- What happens to household data when the last member deletes their account
- ~~Invite token lifetime and reuse~~ It does not expire, and several people may use it (`app-household-ui` D6)

## Notes from `api-conventions`
- Account deletion ends every session of the user (`openspec/specs/contract/api-auth-tokens`, "Account deletion ends every session")
- A join must not depend on reissuing tokens: every request acts on the household the user belongs to when the backend handles it (`openspec/specs/contract/api-auth-tokens`, "Requests act on the user's current household")

## Notes from `contract-auth-recipe-api`
- This chunk adds its own request and response types, paths, limits and validators to `contract/` in its own change, following `contract/AGENTS.md` §4 (`<Area>Paths`, `<Area>Limits`, `validate<Request>()`), and settles their open questions in the same interview (`openspec/changes/archive/2026-12-19-contract-auth-recipe-api/decisions.md` D2)

## Notes from `be-recipes`
- `recipes.recipes.household_id` has no foreign key to the household, so nothing removes or moves recipes by itself: merging a household moves its recipes, and deleting a household must delete its recipes too

## Notes from `be-auth`
- Deleting the user's row ends every session: the database deletes the sessions and refresh tokens with it
- To check in Apple's rules: whether account deletion must also revoke Apple's own token, which would need an authorization code from the app

## Notes from `be-profile`
- Members' names are in `identity.users.name` and can be `NULL`; nobody else's email address is shown (design 6.2 has names only)
- Move a user with `UserRepository.save`: it changes only the household, also while the user is signing in

## Notes from `app-household-ui`
- The app needs, before a join, the invited household's name and members from the invite code, and a "not found" for an unknown code
- A member's name can be `null`; the app has to know which member is the user
