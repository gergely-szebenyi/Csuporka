# Interjú-kvíz témák

Alapkérdések, amiket egy valós interjún is feltehetnek. A lista a munka során bővül: ami a projektben előkerül, bekerül ide. A kérdések ismétlődhetnek. A cél a nagy kép, nem a részletek.

Jelölés: `[x]` már volt kvízen (dátummal), `[ ]` még nem volt.

## Git

- [x] 2026-12-29: Mi a commit, a branch és a HEAD? Mit tárol valójában a Git?
  - Commit: megváltoztathatatlan snapshot, hivatkozik a szülőjére. Branch: mozgatható mutató egy commitra. HEAD: ahol állsz; detached, ha közvetlenül commitra mutat.
- [x] 2026-12-29: Working tree, staging area, helyi repó, remote: hogyan jut el egy változás a pushig?
  - `add` → staging, `commit` → helyi repó (`.git`), `push` → remote. A staging miatt te döntöd el, mi kerül egy commitba.
- [x] 2026-12-29: `fetch` vs. `pull`; miért utasíthat vissza a remote egy pusht?
  - A fetch a `.git`-be tölt és az `origin/main`-t lépteti; a pull be is építi (merge vagy rebase). Non-fast-forward elutasítás: pull, teszt, push, nem `--force`.
- [x] 2026-12-29: Merge vs. rebase; mi a fast-forward, és mikor ne rebase-elj?
  - Merge: merge commit, valódi history. Rebase: új commitok, egyenes history; mások által használt branchet ne. Fast-forward: csak a mutató lép előre.
- [x] 2026-12-29: Hogyan keletkezik és hogyan oldasz fel egy konfliktust?
  - Ugyanazt a részt módosítja két ág. Helyes változat kialakítása, teszt, `add`, `commit` vagy `rebase --continue`; menekülés: `--abort`.
- [x] 2026-12-29: Visszavonás: `restore`, `reset`, `revert`, `commit --amend`. Melyik biztonságos push után? Mire jó a `reflog`?
  - Nem commitolt: `restore`. Helyi commit: `amend`, `reset --soft HEAD~1`. Pusholt: `revert`. A `reflog` visszahozza az elveszett commitot.
- [x] 2026-12-29: `.gitignore` és titkok: mit teszel, ha egy jelszó bekerült egy pusholt commitba?
  - Először rotáld a kulcsot; a history tisztítása önmagában kevés. A `.gitignore` csak a még nem követett fájlokra hat.
- [x] 2026-12-29: Branch-stratégiák: trunk-based vs. feature branch + pull request; milyen a jó commit?
  - Trunk-based: kis lépések a `main`-re, erős CI kell. Feature branch + PR: review a merge előtt. Jó commit: egy logikai változás, működő állapot, az üzenet a miértet is elmondja.

## Compose

- [x] 2026-12-28: Mi a recomposition, mitől skippable egy composable, miért számít a stabilitás (`List` vs. `ImmutableList`)?
  - A három fázis: composition (mi), layout (hol, mekkora), drawing (hogyan). Gyorsan változó értéket a lehető legkésőbbi fázisban olvass (`graphicsLayer {}`, `offset {}`).
  - Strong skipping (Kotlin 2.0.20 óta alapértelmezett): instabil paramétert referencia szerint hasonlít, a lambdákat memoizálja.
  - Diagnosztika: Layout Inspector recomposition-számláló, Compose compiler riport.
- [x] 2026-12-28: State hoisting: miért jó, mikor maradhat az állapot belül?
  - Egy igazságforrás, a hívó irányít, újrahasználható; unidirectional data flow. Belül marad, ha kívül senkit nem érdekel (fókusz, scroll, animáció).
  - `remember` vs. `rememberSaveable`; state holder osztályok (`rememberLazyListState`).
- [x] 2026-12-28: `compositionLocalOf` vs. `staticCompositionLocalOf`; mikor ne használj CompositionLocalt?
  - A sima követi, ki olvasta, és csak azt futtatja újra; a static mindent a provider alatt, de olcsóbb olvasni. Téma → static.
  - Csak „környezeti” értékre, üzleti adatra nem (rejtett függőség).
- [ ] Side effectek: `LaunchedEffect`, `DisposableEffect`, `SideEffect`, `rememberCoroutineScope`. Mikor melyik?
- [ ] Lazy listák: miért kell `key`, mi a `contentType`?

## Kotlin Multiplatform

- [x] 2026-12-28: `expect`/`actual` vs. interfész + DI.
  - Az `expect`/`actual` fordítási idejű, platformonként egy implementáció. Kicsi, állapot nélküli platformhívásra jó (`isReducedMotionEnabled`).
  - Interfész + DI, ha fake kell a tesztben, ha függősége van (`Context`), vagy ha több implementáció lehet.
- [ ] Mi kerül közös kódba és mi platformkódba? Mi a source set (`commonMain`, `androidMain`, `iosMain`)?
- [ ] Hogyan látja az iOS a Kotlin kódot (framework, Swift-interop korlátai)?

## Tesztelés

- [x] 2026-12-28: Miért valódi eszközön futnak a UI-tesztek, és mi az ára?
  - Hűség (fontok, mérés, insetek), iOS-t csak szimulátoron lehet tesztelni, pixel-ellenőrzés. Ára: lassú, CI-infrastruktúra, flakiness.
  - Tesztpiramis: sok unit, kevesebb integrációs, kevés UI/E2E.
- [ ] Fake vs. mock: miért fake-eket használunk?
- [ ] Mit tesztel egy unit-, egy integrációs és egy E2E-teszt?
- [ ] Integrációs teszt valódi adatbázissal: miért Testcontainers és nem H2? Mi a cached Spring context?

## Architektúra

- [ ] MVI: State, Action, Event. Miért egyirányú az adatfolyam?
- [ ] Mi a ViewModel feladata, és mi az, ami nem az övé?
- [ ] Rétegek (data, domain, presentation): mi hova kerül, és miért?
- [ ] Miért vannak a feature-ök külön modulokban?
- [ ] Dependency injection: mit old meg (Koin, Spring)?
- [ ] Modular monolith vs. mikroszolgáltatás: miben más, mikor melyik?

## Coroutine és Flow

- [ ] Mi a `suspend` függvény? Miben más, mint egy szál?
- [ ] Scope-ok és structured concurrency: mi történik, ha egy gyerek coroutine elhasal?
- [ ] Dispatcherek: `Main`, `IO`, `Default`.
- [ ] `Flow` vs. `StateFlow` vs. `SharedFlow`; hideg vs. meleg.

## Backend (Spring)

- [ ] Mi a bean és a Spring context (ApplicationContext)? Hogyan köti össze a Spring az objektumokat?
- [ ] Mi történik egy HTTP-kérés útján a controllertől az adatbázisig?
- [ ] Mit csinál a `@Transactional`, és mikor nem működik (self-invocation)?
- [ ] Constructor injection: miért ezt használjuk?
- [ ] Konfiguráció és titkok: miért környezeti változóból?
- [ ] Profilok (`local`, `staging`, `prod`): mi dől el bennük, és miért indításkor, nem a buildben?

## REST, HTTP, adatbázis

- [ ] HTTP-metódusok és idempotencia (GET, POST, PUT, PATCH, DELETE).
- [x] 2026-12-28: Státuszkódok: 200, 201, 204, 400, 401, 403, 404, 409, 500. Mikor melyik?
  - 400: maga a kérés hibás (olvashatatlan vagy szabályt sért). 401: nem tudjuk, ki vagy (hiányzó vagy rossz token). 403: tudjuk, ki vagy, de nincs jogod.
  - Hibás UUID a path-ban és más háztartás adata: 404, nem 400 vagy 403, így a válasz nem árulja el, hogy létezik-e az elem.
- [x] 2026-12-28: Hibaválasz-szerződés: miért stabil hibakód (RFC 9457 problem), és miért nem a szöveg alapján dönt a kliens?
  - A kód a szerződés, a szöveg fejlesztőknek szól és változhat; az app a kódból választja a saját (magyar) szövegét.
  - Az app `when`-je a kódon legyen kimerítő, de kell ág az ismeretlen kódra is (régi app, új backend): ilyenkor a státusz alapján dönt.
- [x] 2026-12-28: API-kompatibilitás külön kiadott kliensnél: ismeretlen mező, hiányzó mező.
  - Tolerant reader: az ismeretlen mezőt mindkét oldal figyelmen kívül hagyja, így új mező hozzáadása nem töri el a régi verziót.
  - A hiányzó mező hiba, nem csendes `null`: verzióeltérést vagy bugot jelez. Mező törlése vagy átnevezése breaking change.
- [ ] Autentikáció: mi a token (JWT), hogyan működik az access és a refresh token?
- [ ] Index: mire jó, mi az ára?
- [ ] JDBC, JDBC URL, DataSource, connection pool: mi micsoda?
- [ ] Tranzakció, ACID; miért kell optimista zárolás (`@Version`)?
- [ ] Migrációk (Flyway): miért nem generáljuk a sémát?

## Folyamat és döntéshozatal

- [ ] Hogyan bontasz fel egy nagy feladatot (breakdown, kis változások)?
- [ ] Mi a CI feladata, és mit futtatunk benne?

## Build és konténerek

- [ ] Gradle composite build: mit jelent, miben más, mint egy multi-module build vagy egy publikált library?
- [ ] Convention plugin: mit old meg a `subprojects {}` helyett, honnan jön az id-ja?
- [ ] Docker image: multi-stage build, csak JRE a runtime-ban, nem root user. Miért?
- [ ] Konténer runtime Macen (OrbStack, Docker Desktop): miért kell, mi fut benne?
