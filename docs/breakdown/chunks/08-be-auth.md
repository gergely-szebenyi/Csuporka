# Backend sign-in & tokens

| | |
|---|---|
| ID | `be-auth` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 3 |
| Depends on | `be-common` |
| Unlocks | `app-auth-connect`, `be-households` |

## Goal
Google and Apple ID-token verification, user and personal household creation on first sign-in, issuing JWT access (15 min) and rotating refresh tokens (30 days), logout/revocation, rate limiting of the auth endpoints, profile read.

## In scope
- Verify Google and Apple ID tokens
- Create the user and their personal household on first sign-in (registration); sign in existing users
- Issue JWT access tokens (15 min) and refresh tokens (30 days) with rotation and server-side storage
- Logout = refresh token revocation
- Rate limiting of the auth endpoints (email-based, bucket4j, `backend/CLAUDE.md`)
- Profile read endpoint

## Out of scope
- Email verification, forgot password, other providers (excluded)
- JWT verification, current-user principal, users and households tables (`be-common`)
- Household create/join/invite (`be-households`)
- Account deletion (`be-households`)

## Builds on
- `be-common`: users and households tables, JWT verification and principal, error handling, test helpers
- Contract auth types

## Provides
- Sign-in, refresh and logout endpoints for `app-auth-connect`
- Refresh token storage that account deletion in `be-households` revokes

## Done when
- Integration tests: register/login with Google and Apple tokens (mocked verification), refresh rotation, reuse detection/expiry, logout, rate limits

## Decisions from the breakdown
- Custom JWT auth on the backend, not Supabase Auth
- Only Google and Apple; register, login, logout only
- Every user belongs to exactly one household (a personal one when solo), created at first sign-in
- Users table and JWT verification live in `be-common`, so this chunk runs in parallel with `be-recipes` (decided 2026-12-17)

## Open questions for the deep-dive session
- Google/Apple developer console setup (client IDs, Apple Services ID, keys) and who owns it
- Signing key management and rotation (HMAC, `backend/CLAUDE.md`; verification lives in `be-common`)
- Refresh token storage (hashed) and reuse-detection policy
- Rate limit bucket keys, limits and bucket storage
- Apple: handling of hidden email / name only on first sign-in
- Multiple devices per user
