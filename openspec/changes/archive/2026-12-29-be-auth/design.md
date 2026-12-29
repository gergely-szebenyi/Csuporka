# Design

## Context

`:identity` stores users and households and has no endpoint. `:common` issues and checks access tokens, already treats sign-in and refresh as public, and has the texts of both 401 codes. See proposal.md for the motivation.

## Goals / Non-Goals

**Goals:**
- One verifier for both providers, whose only difference is configuration.
- Refresh, reuse and logout meet at one locked row, so no order of requests leaves a working token behind.

**Non-Goals:**
- Hooks for other providers.

## Decisions

**Packages (D11).** In `com.prekogdevs.csuporka.backend.identity`:
- `domain`: `Session`, `SessionRepository`, `ProviderTokenVerifier` (interface: provider, ID token, raw nonce → provider user ID).
- `service`: `AuthService` (sign-in, refresh, logout), `RefreshTokens` (generate and hash), `ExpiredSessionCleanup`.
- `infra`: the entities and adapter of the two tables; `infra.provider` with the verifier, the key sources and `AuthProperties`.
- `api`: `AuthController`.

`:identity` adds the web MVC, security and OAuth2 resource server starters, as `:common` has them. `@EnableScheduling` goes to `:app`'s `ApplicationConfig`.

**Verifier (D2, D3).** One `NimbusJwtDecoder` per provider, built on a Nimbus `DefaultJWTProcessor` with an RS256 key selector. Nimbus's own claims check is switched off, because it reads the system clock; Spring's validators do the work with the injected `Clock`: `JwtTimestampValidator(60 s)` with `setAllowEmptyExpiryClaim(false)`, then issuer, audience and subject. The issuer is compared as a string, since Google's second form is not a URL. The nonce is compared after decoding, because it differs per request.

The decoders are not beans of type `JwtDecoder`: the resource server must keep finding only the access-token decoder.

`BadJwtException` (and its subclass for failed validators) means a rejected token. Any other `JwtException` means that the token could not be checked; it is left alone and becomes a 500 (D5).

**Key source (D5).** Nimbus's `JWKSourceBuilder` with a `DefaultResourceRetriever` (2 s, 5 s, size limit) and its default cache of 5 minutes, which picks up both new and withdrawn keys, and its default rate limit. The sources are one bean, `ProviderKeySources`, so tests can replace exactly this. The key addresses are constants, not configuration.

**Configuration (D4).** `AuthProperties` (`csuporka.auth`) drops blank entries and requires at least one ID per provider. The container CI job uses the `local` profile and needs no change.

**Migration (D7, D8).** `V<time of writing>__create_session_tables.sql`:
- `identity.sessions`: `id uuid` primary key; `user_id uuid not null` referencing `identity.users` with `on delete cascade`, indexed; `created_at`, `expires_at timestamptz not null`; index on `expires_at`.
- `identity.refresh_tokens`: `token_hash text` primary key, exactly 64 characters; `session_id uuid not null` referencing `identity.sessions` with `on delete cascade`, indexed; `created_at timestamptz not null`; `rotated_at timestamptz null`. A partial unique index on `session_id where rotated_at is null` allows one current token per session.

**Sign-in (D6).** The token is checked before any transaction, so a slow provider never holds a database connection. Then one `TransactionTemplate` call finds or creates the user and household, and creates the session. A `DataIntegrityViolationException` rolls everything back, and the call runs once more in a new transaction, where it finds the user.

**Refresh (D9).** In one transaction:
1. Look up the session ID by the token's hash, as a plain value and not as an entity, so that nothing stale stays in Hibernate's cache. None: rejected.
2. Lock the session row. Gone: rejected.
3. Read the token's `rotated_at`. Set: delete the session, rejected. This comes before the expiry check.
4. `expires_at` reached: rejected; the cleanup deletes it later.
5. Mark the token as rotated, insert the new one, move `expires_at` to 30 days from now.

The transaction returns "rejected" as a value. `AuthService` throws only after the commit; an exception inside would roll the deletion back.

**Logout.** Deletes the session by its ID and the user's ID; deleting nothing is also 204. The delete waits for a running refresh's lock and then removes the new token too.

**Errors.** `:common` gains `RejectedTokenException(code)`, limited to `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN`, and its handler. Endpoints declare the codes with `@ApiErrors`.

**Tests (D12).** `:identity`'s test fixtures get a provider-token builder with its own RSA key and a configuration that replaces `ProviderKeySources` with the public half; `@EndToEndTest` imports it and sets two client IDs per provider. `IdentityTestApplication` additionally imports the test clock, the access-token beans and the same settings, because the module now needs them. Race tests follow `RecipeConcurrencyTest`: they hold the row lock and wait until Postgres reports the waiting requests.

## Risks / Trade-offs

- [Forged tokens with unknown key IDs make the backend ask the provider for keys, and there is no rate limiting on sign-in in v1] → Nimbus limits the fetches; beyond the limit such requests get 500 until its interval (30 s) passes, and so can a real sign-in that arrives in the same window with a brand-new key. Accepted for v1.
- [A lost refresh response signs the user out at the next refresh] → Already accepted in `api-auth-tokens`, "Next refresh after a lost rotation".
- [No real provider token is tried in this change] → The first one comes in `app-auth-connect`; the checks follow the providers' documentation.
- [Rotated tokens pile up while a session lives, one row per refresh] → At most a few dozen small rows on a day of use; they go with the session.

## Migration Plan

The migration only adds two tables. The servers do not exist yet; the `infra-vps` chunk gets a note about the two new variables.
