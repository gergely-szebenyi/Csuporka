# Interjú-kvíz témák

Alapkérdések, amiket egy valós interjún is feltehetnek. A lista a munka során bővül: ami a projektben előkerül, bekerül ide. A kérdések ismétlődhetnek. A cél a nagy kép, nem a részletek.

Jelölés: `[x]` már volt kvízen (dátummal), `[ ]` még nem volt.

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

## Architektúra

- [ ] MVI: State, Action, Event. Miért egyirányú az adatfolyam?
- [ ] Mi a ViewModel feladata, és mi az, ami nem az övé?
- [ ] Rétegek (data, domain, presentation): mi hova kerül, és miért?
- [ ] Miért vannak a feature-ök külön modulokban?
- [ ] Dependency injection: mit old meg (Koin, Spring)?

## Coroutine és Flow

- [ ] Mi a `suspend` függvény? Miben más, mint egy szál?
- [ ] Scope-ok és structured concurrency: mi történik, ha egy gyerek coroutine elhasal?
- [ ] Dispatcherek: `Main`, `IO`, `Default`.
- [ ] `Flow` vs. `StateFlow` vs. `SharedFlow`; hideg vs. meleg.

## Backend (Spring)

- [ ] Mi történik egy HTTP-kérés útján a controllertől az adatbázisig?
- [ ] Mit csinál a `@Transactional`, és mikor nem működik (self-invocation)?
- [ ] Constructor injection: miért ezt használjuk?
- [ ] Konfiguráció és titkok: miért környezeti változóból?

## REST, HTTP, adatbázis

- [ ] HTTP-metódusok és idempotencia (GET, POST, PUT, PATCH, DELETE).
- [ ] Státuszkódok: 200, 201, 204, 400, 401, 403, 404, 409, 500. Mikor melyik?
- [ ] Autentikáció: mi a token (JWT), hogyan működik az access és a refresh token?
- [ ] Index: mire jó, mi az ára?
- [ ] Tranzakció, ACID; miért kell optimista zárolás (`@Version`)?
- [ ] Migrációk (Flyway): miért nem generáljuk a sémát?

## Folyamat és döntéshozatal

- [ ] Hogyan bontasz fel egy nagy feladatot (breakdown, kis változások)?
- [ ] Mi a CI feladata, és mit futtatunk benne?
