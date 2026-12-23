# Tasks

## 1. Prerequisites

- [x] 1.1 The user starts OrbStack; verify `docker info` succeeds, `docker buildx version` prints a version (BuildKit is available), and `docker compose up -d` in `backend/` starts `csuporka-postgres-1`

## 2. Dockerfile and ignore file

- [x] 2.1 Create `backend/Dockerfile.dockerignore` with the list in design ("Ignore file"); verify what the build receives with a throwaway check in the scratchpad: a `check.Dockerfile` (`FROM busybox`, `COPY . /ctx`, `RUN find /ctx -maxdepth 2 | sort`) next to a copy of the ignore file named `check.Dockerfile.dockerignore`, built from the repository root with `--progress=plain --no-cache`; the listing shows `contract`, `backend` and `gradle`, and no `.env*`, `.git`, `mobile`, `docs`, `build` or `.gradle` entry (file names only: never open a `.env` file); then delete the check files
- [x] 2.2 2.2 Create `backend/Dockerfile` per design ("Dockerfile"); verify `docker build -f backend/Dockerfile -t csuporka-backend .` in the repository root succeeds, the build log shows `:app:bootJar` and no `test` task, and note in the task whether Gradle used the image's JDK or downloaded one — 2026-12-23: build passed in 165 s; Gradle used the image's JDK (no JDK download, only the Gradle distribution)
- [x] 2.3 Verify the Gradle cache mount: add a temporary file under `backend/` so the build step runs again, rebuild, then delete the file; the Gradle wrapper and the dependencies are not downloaded again, and the build is faster than the first one — 2026-12-23: 8 s instead of 165 s, no download. Changed during implementation: the first plan used `--no-cache`, but BuildKit skips cache mounts under `--no-cache` (probed), so that check could never pass

## 3. Image behavior

- [x] 3.1 Verify the runtime: `docker run --rm --entrypoint java csuporka-backend -version` reports Zulu 25, and `docker run --rm --entrypoint sh csuporka-backend -c 'command -v javac'` finds nothing
- [x] 3.2 Verify that `docker run --rm csuporka-backend` with no profile and no `DB_*` variable stops at startup and exits with a non-zero code
- [x] 3.3 With the compose database running, start `docker run -d --name backend --network host -e SPRING_PROFILES_ACTIVE=local csuporka-backend`; verify the log shows Flyway running and the backend started; verify `docker exec backend grep Uid /proc/1/status` shows a non-zero user id; the user opens `http://localhost:8080/actuator/health` in a browser and sees exactly `{"status":"UP"}`; then stop and remove the container — 2026-12-23: started, Flyway ran, uid 999; the exact health answer was confirmed by the CI `image` job (run 51355821535: `Health answered {"status":"UP"}`), since the browser screenshot did not come through
- [x] 3.4 Add the "Container image" section to `backend/README.md` and the `docker build` and `docker run` commands to `backend/AGENTS.md` §8, per design ("Documentation"); verify the README commands run as written

## 4. CI image check

- [x] 4.1 Add the `image` job to `.github/workflows/backend.yml` per design ("CI `image` job"); verify the file parses as YAML, the job has `needs: build`, a `postgres:17` service with the `csuporka` database, user and password, no registry login or push step, and no `DB_*` or Supabase variable
- [x] 4.2 Update `backend/AGENTS.md` §3 (the Dockerfile and the CI `image` job), the third change in `docs/breakdown/chunks/02-be-scaffolding.md`, and the backend line of `docs/breakdown/OVERVIEW.md` if it lists what exists; verify every file path they name exists
- [x] 4.3 After the user approves the commits and the push, verify on GitHub that the backend workflow's `build` and `image` jobs both pass on that push (`gh run view`), and that the `image` job's log shows the health answer `{"status":"UP"}` — 2026-12-23: run 51355821535 on 48276ec, both jobs passed

## 5. Final checks

- [x] 5.1 Verify `./gradlew build` in `backend/` still passes, and `openspec validate be-scaffolding-container --strict` reports the change valid
- [x] 5.2 Verify `git status` lists no `.env` file and no build output among the files to commit

## Workflow follow-up

- Archive the change and sync `backend/backend-container` into the main specs after the user's review.
