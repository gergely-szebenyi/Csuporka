# Tasks

## 1. Spec review

- [ ] 1.1 The user runs `/openspec-artifact-review` or `/openspec-artifact-review-light` on this change in a fresh session, and every finding is fixed or consciously accepted; a fix that needs a new choice goes into `decisions.md` as a new decision first. Verify: `openspec/changes/api-conventions/review.md` exists and records an outcome for every finding.
- [ ] 1.2 Run `openspec validate api-conventions --strict`. Verify: it reports the change as valid.

## 2. Breakdown documents

- [ ] 2.1 In `docs/breakdown/chunks/01-contract.md`, mark as answered, with a pointer to the spec: versioning strategy (`api-conventions`, "Endpoints share a versioned base path"), date/time representation (`api-conventions`, "Timestamps are UTC with milliseconds" and "Calendar days and times of day are in Budapest time"), pagination (`api-conventions`, "Lists are returned whole"; the longest plan range stays with `be-planner`) and the error code catalogue (`api-errors`). Leave the serialization library open for the contract code change. Verify: these four questions point to their spec and only the serialization library, variety chips and regeneration remain open.
- [ ] 2.2 In `docs/breakdown/OVERVIEW.md`, mark "Error code catalogue" under the global open questions as answered, with a pointer to `openspec/specs/contract/api-errors`, and say that features may add codes. Verify: the line is struck through and names the spec.
- [ ] 2.3 In `docs/breakdown/chunks/04-be-common.md`, mark "Error code catalogue boundaries" as answered: the general codes live in `api-errors`, and feature chunks add their own. Verify: the question points to `api-errors`.
- [ ] 2.4 In `docs/breakdown/chunks/08-be-auth.md`, mark "Multiple devices per user" and the reuse-detection part of "Refresh token storage (hashed) and reuse-detection policy" as answered, with a pointer to `api-auth-tokens`; keep refresh token storage, signing keys, rate limit keys and Apple's hidden email open. Verify: both answers name `api-auth-tokens` and the other questions are unchanged.
- [ ] 2.5 In `docs/breakdown/chunks/05-app-api-client.md`, note under "Timeouts and retries" that the retry rules are answered (no automatic resend of creates, no retry after 429, one repeat after a refresh: `api-conventions` and `api-auth-tokens`), and that timeouts stay open. Verify: the question names both specs and still lists timeouts as open.

## Workflow follow-up

- Commit the change, then archive it after the review, so the specs move to `openspec/specs/contract/api-*` and the domain spec changes are merged.
- Then start the contract code change: the Kotlin types, the serialization library and the round-trip tests (D31).
