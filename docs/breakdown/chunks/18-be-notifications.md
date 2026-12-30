# Backend reminders & push

| | |
|---|---|
| ID | `be-notifications` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 5 |
| Depends on | `be-planner` |
| Unlocks | `app-notifications-connect` |

## Goal
Device token registry, notification preferences (time, default 10:00, in Budapest time), scheduler that finds users whose current 7-day window has an empty day at their reminder time, FCM sender.

## In scope
- Device token registry (per user, multiple devices)
- Notification preferences: enabled, time (default 10:00); no timezone preference, times are in Budapest time (`openspec/specs/contract/api-conventions`, "Calendar days and times of day are in Budapest time")
- Scheduler: at each user's reminder time, check whether the current 7-day window has an empty day
- FCM sender (APNs via FCM)

## Out of scope
- Client push handling (`app-notifications-ui`, `app-notifications-connect`)

## Builds on
- Plan data from `be-planner`

## Provides
- Working reminder pipeline

## Done when
- Scheduler tests cover the incomplete-week rule and Budapest daylight-saving changes
- A reminder reaches a test device via FCM from a local backend (on staging in `app-staging-check`)

## Decisions from the breakdown
- Server push via FCM
- Rule considers the whole current 7-day period, not just tomorrow

## Open questions for the deep-dive session
- Scheduler mechanism (Spring @Scheduled vs. Quartz/db-lock) for a single VPS instance
- Firebase service account handling
- Stale token cleanup
- Exact definition of 'current 7-day period' (today + 6?)

## Notes from `contract-auth-recipe-api`
- This chunk adds its own request and response types, paths, limits and validators to `contract/` in its own change, following `contract/AGENTS.md` §4 (`<Area>Paths`, `<Area>Limits`, `validate<Request>()`), and settles their open questions in the same interview (`openspec/changes/archive/2026-12-19-contract-auth-recipe-api/decisions.md` D2)

## Notes from `app-notifications-ui`
- The app registers a device with its Firebase installation ID (FID). Send with the field `fid` of the HTTP v1 API; the registration token is deprecated
- The app opens Tervező on a tap by itself. The message needs only a title and a text (Figma 7.5), sent as a notification message, so that the system shows it
