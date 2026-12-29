# VPS infrastructure & manual deployment

| | |
|---|---|
| ID | `infra-vps` |
| Area | Infrastructure (VPS) |
| Size | M |
| Wave | 8 |
| Depends on | `app-planner-connect`, `app-shopping-connect`, `app-household-connect`, `app-notifications-connect` |
| Unlocks | `app-staging-check` |

## Goal
VPS provisioning, Docker runtime, reverse proxy with TLS, staging and production environments, Supabase databases per environment, secrets handling, backups, documented manual deploy script.

## In scope
- Provision and harden the VPS (users, firewall, updates)
- Docker runtime; reverse proxy with TLS (domain + certificates)
- Staging and production environments side by side
- Supabase projects/databases per environment, connection config
- Secrets handling
- Set `GOOGLE_CLIENT_IDS` and `APPLE_CLIENT_IDS` (comma-separated, not secret) on both servers; the backend does not start without them (`be-auth` D4)
- Database backup approach
- Documented manual deploy script (build, ship, migrate, restart, rollback)
- The reverse proxy limits the size of request bodies, because the backend sets no limit (`api-conventions` D15)
- Replace the app's `.invalid` staging and production base URLs with the chosen domains (`mobile/shared/src/commonMain/kotlin/com/prekogdevs/csuporka/mobile/network/BaseUrl.kt`, `app-api-client` D6)
- The reverse proxy never sends `Retry-After: 0`: Android's HTTP engine may repeat a request by itself after a 503 that carries it (`app-api-client`, design "Risks")
- The backend's port is reachable only through the proxy: bound to localhost or an internal Docker network, never published on the host's public interface

## Out of scope
- Automated CD (excluded)
- Store release of the app (excluded)

## Builds on
- The finished backend, shipped as the container image from `be-scaffolding`
- The finished app: every connect chunk, verified against a local backend

## Provides
- Reachable HTTPS staging and production backends
- A repeatable deploy routine
- The staging backend `app-staging-check` verifies against

## Done when
- Finished backend deployed to staging and production via the script; health endpoint reachable over HTTPS
- Rollback procedure tested once

## Decisions from the breakdown
- Custom VPS, no cloud host
- Staging + production
- Manual deploy script instead of CD
- Done at the very end, once the app is finished: nothing before `app-staging-check` needs a server (decided 2026-12-28)

## Open questions for the deep-dive session
- VPS provider and size
- Domain names for staging/prod
- Reverse proxy choice (Caddy, nginx, Traefik)
- Supabase plan, connection pooling, backups (Supabase-managed vs. own dumps)
- Monitoring/alerting for the VPS
- Size of the reverse proxy's request body limit
