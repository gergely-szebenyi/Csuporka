# Fogalmak és technológiák

Mit használunk a projektben, és miért, egy-egy mondatban, a breakdown hullámai (wave) szerint. A ⭐ jelűeket mindenképp érdemes megtanulni: iparági standardok vagy alapfogalmak. A kvízkérdések és a kulcsválaszok a `quiz-topics.md` fájlban vannak.

## Tanulási sorrend

- [x] 1. Git
- [ ] 2. HTTP, REST, JSON
- [ ] 3. Dependency injection és rétegzés
- [ ] 4. SQL, tranzakció, migráció
- [ ] 5. Spring Boot
- [ ] 6. Autentikáció, JWT
- [ ] 7. Coroutine-ok, Compose, MVI
- [ ] 8. Tesztelés, Docker, CI

## Wave 1: alapok

### Közös, architektúra

- ⭐ **Git:** verziókezelő, amely visszakövethetővé teszi a változásokat.
- ⭐ **Kliens–szerver, HTTP, REST:** az app HTTP-kérésekkel (GET, POST, PUT, DELETE) éri el a backendet, amely státuszkóddal válaszol.
- ⭐ **JSON és szerializáció:** a Kotlin-objektumokat szöveggé alakítjuk és vissza (`kotlinx.serialization`), hogy átmenjenek a hálózaton.
- ⭐ **API-szerződés, DTO:** a hálózaton utazó típusokat egy helyen írjuk le, hogy a két oldal ne csússzon szét.
- ⭐ **Domain modell:** az üzleti fogalmak (recept, terv, háztartás) saját típusokat kapnak, a hálózattól és az adatbázistól függetlenül.
- ⭐ **Rétegzés:** a domain, az adatelérés és a felület külön van, így külön cserélhető és tesztelhető.
- ⭐ **Dependency injection:** az osztály kívülről kapja a függőségeit (backenden Spring, appban Koin), ezért könnyű tesztelni.
- ⭐ **UTC és időzónák:** az időpont UTC-ben utazik, a naptári nap viszont budapesti idő szerint értendő.
- **Spec-vezérelt fejlesztés (OpenSpec):** előbb a döntést és az elvárt viselkedést írjuk le, utána kódolunk.

### Build, CI

- ⭐ **Gradle:** lefordítja, teszteli és csomagolja a projektet, és kezeli a függőségeket.
- **Version catalog:** minden verziószám egy fájlban van, így a három build ugyanazt használja.
- **Composite build:** a három önálló build forrásból látja egymást, publikálás nélkül.
- **Convention plugin:** a backend modulok közös buildbeállítása egy helyen van.
- ⭐ **CI (GitHub Actions):** pushkor gépek buildelnek és tesztelnek, így a hiba hamar kiderül.

### Backend

- ⭐ **JVM, JDK, JRE:** a Kotlin bájtkódra fordul, amelyet a JVM futtat.
- ⭐ **Spring Boot:** a backend keretrendszere, amely összerakja az objektumokat és kiszolgálja a kéréseket.
- **Moduláris monolit:** egy alkalmazás, belül elválasztott modulokkal, mert ez egyszerűbb a mikroszolgáltatásoknál.
- ⭐ **PostgreSQL, SQL:** relációs adatbázis, amely táblákban, szabályokkal védve tárolja az adatokat.
- ⭐ **Flyway-migráció:** a séma változásai verziózott SQL-fájlok, így minden környezet ugyanoda jut.
- ⭐ **Docker, Compose:** az alkalmazás a futtatókörnyezetével együtt egy image-be kerül, a Compose pedig a helyi adatbázist indítja.
- ⭐ **Konfiguráció, profilok, titkok:** a környezetfüggő értékek és jelszavak kívülről jönnek, nem a kódból.
- **Health check:** egy végpont, amely megmondja, hogy fut-e a backend.

### Mobil

- ⭐ **Kotlin Multiplatform:** egy Kotlin-kód fut Androidon és iOS-en, a platformfüggő részek `expect`/`actual` párok.
- ⭐ **Compose:** deklaratív UI, ahol az állapotból következik a képernyő (Multiplatform változattal iOS-en is).
- ⭐ **MVI, egyirányú adatfolyam:** az állapot lefelé, a felhasználói művelet felfelé megy; ezt a mintát választottuk, a valódi képernyők a wave 3-ban jönnek.
- **Navigation Compose:** típusos útvonalakkal vált a képernyők között.
- **String resource-ok:** a szövegek a kódon kívül vannak, így fordíthatók.
- ⭐ **Típusos hibakezelés (`Result`, sealed típusok):** a hiba is visszatérési érték, ezért a fordító segít minden esetet kezelni.

### Tesztelés

- ⭐ **Unit, integrációs és UI-teszt:** külön ellenőrizzük a logikát, az együttműködést és a képernyőt.
- ⭐ **Testcontainers:** az integrációs tesztek eldobható, valódi PostgreSQL-t kapnak.

## Wave 2: közös működés

### Backend (`be-common`)

- ⭐ **JPA/Hibernate (ORM):** a táblasorokat Kotlin-objektumokra képezi le.
- ⭐ **Repository minta:** a domain egy interfészt lát, az adatbázis részletei mögötte vannak.
- ⭐ **Kulcsok, megszorítások, indexek:** a primary és foreign key, valamint a unique szabály az adatok helyességét védi, az index a keresést gyorsítja.
- **UUID azonosító:** központi számláló nélkül is egyedi, és nem találgatható sorban.
- ⭐ **Tranzakció, ACID:** az összetartozó írások vagy mind sikerülnek, vagy egyik sem.
- ⭐ **Autentikáció és autorizáció:** az első azt dönti el, ki vagy, a második azt, mihez férsz hozzá.
- ⭐ **JWT, access és refresh token:** az aláírt, 15 perces access token igazolja a felhasználót, a refresh token (`be-auth`, wave 3) kér majd újat.
- ⭐ **Spring Security:** szűrőlánc, amely a controller előtt ellenőrzi a tokent.
- ⭐ **Egységes hibaválasz (RFC 9457):** minden hiba azonos formájú és stabil kódot hordoz, így a kliens nem szövegből találgat.
- **Globális exception handler:** egy helyen lesz a kivételekből HTTP-válasz.
- ⭐ **OpenAPI:** az API géppel olvasható leírása, amelyet a kódból generálunk.

### App (`app-design-system`, `app-api-client`)

- ⭐ **Design system, tokenek:** a színek, betűk, térközök és közös komponensek egy helyen vannak, ezért egységes a felület.
- **CompositionLocal:** a témát paraméterezés nélkül adja le a komponensfának.
- ⭐ **State hoisting:** a komponens kívülről kapja az állapotát, ezért újrahasználható.
- ⭐ **Akadálymentesség:** a nagy betű, az érintési méret és a csökkentett mozgás is számít.
- ⭐ **Coroutine, `suspend`:** a hálózati várakozás nem blokkolja a szálat, és megszakítható.
- **Ktor Client:** a közös HTTP-kliens, alatta Androidon OkHttp, iOS-en Darwin motorral.
- ⭐ **Timeout, retry, idempotencia:** a létrehozást nem küldjük újra magunktól, mert duplázhatna.
- ⭐ **HTTPS/TLS:** titkosítja a forgalmat, titkosítatlan HTTP csak helyi fejlesztéshez engedett.
- **MockEngine:** hamis HTTP-válaszokkal teszteli a klienst, szerver nélkül.

## Wave 3: funkciók

### Backend (`be-recipes`)

- ⭐ **CRUD végpont rétegei:** a controller fogadja a kérést, a service dönt és tranzakciót nyit, a repository az adatbázissal beszél.
- ⭐ **Egy-a-többhöz kapcsolat, `ON DELETE CASCADE`:** a hozzávalók külön táblában a receptre mutatnak, és vele együtt törlődnek.
- ⭐ **Versenyhelyzet és sorzár (`SELECT ... FOR UPDATE`):** ha ketten egyszerre módosítják ugyanazt a receptet, a második megvárja az elsőt.
- **Optimista és pesszimista zárolás:** az első utólag veszi észre az ütközést, a második előre lefoglalja a sort; itt a másodikat használjuk.
- ⭐ **N+1 lekérdezés, `JOIN FETCH`:** a recepteket a kategóriáikkal egy lekérdezés hozza, nem receptenként egy újabb.
- **Lazy loading:** a Hibernate a kapcsolt sorokat csak akkor tölti be, amikor hozzájuk nyúlunk.
- **Collation (rendezési szabály):** ez mondja meg az adatbázisnak a magyar ábécérendet, például hogy a `cs` a `c` után jön.
- ⭐ **Adatok elkülönítése háztartásonként:** minden lekérdezés a háztartásra is szűr, ezért más receptje 404, mintha nem is létezne.
- **HTTP message converter:** a Spring ezzel alakítja a JSON-t objektummá; ha több is van, számít, melyik jut szóhoz.

### Backend (`be-auth`)

- ⭐ **OpenID Connect, ID token:** a Google vagy az Apple aláírt tokennel igazolja, ki lépett be, így nekünk nem kell jelszót tárolni.
- ⭐ **Nyilvános kulcsú aláírás (RS256), JWKS:** a szolgáltató titkos kulccsal ír alá, mi a közzétett nyilvános kulcsával ellenőrzünk.
- ⭐ **`iss`, `aud`, `exp` ellenőrzése:** az aláírás kevés; azt is nézzük, ki adta ki a tokent, a mi appunknak szól-e, és nem járt-e le.
- ⭐ **Nonce:** egyszer használt véletlen érték, amely miatt egy ellopott ID tokennel nem lehet máshol belépni.
- ⭐ **Refresh token rotáció, újrahasználat felismerése:** minden frissítés új tokent ad; ha a régi újra felbukkan, valaki ellophatta, ezért a munkamenet véget ér.
- ⭐ **Hashelés:** az adatbázisban csak a token lenyomata van, ezért egy kiszivárgott adatbázissal nem lehet belépni.
- **Munkamenet (session) eszközönként:** a telefonos kijelentkezés nem lépteti ki a tabletet.
- **Tranzakció és kivétel:** a tranzakcióban dobott kivétel mindent visszavon, ezért a hibát néha csak a mentés után szabad eldobni.
- **Unique szabály versenyhelyzetben:** két egyszerre érkező első belépésből az adatbázis csak egyet enged felhasználót létrehozni, a másik újrapróbálja.
- **Ütemezett feladat (`@Scheduled`):** a szerver magától, naponta egyszer törli a lejárt munkameneteket.
- **Gyorsítótár lejárattal (TTL):** a szolgáltató kulcsait 5 percig megjegyezzük, nem kérjük le minden belépéskor.

### Backend (`be-profile`)

- ⭐ **Claim:** az ID token egy-egy állítása a felhasználóról, például a neve vagy az e-mail-címe; hiányozhat is.
- ⭐ **Személyes adat minimalizálása:** csak azt tároljuk, amit meg is mutatunk, és a naplóba név vagy e-mail sosem kerül.
- ⭐ **Visszafelé nem kompatibilis (breaking) változás:** ha egy kérés új kötelező mezőt kap, a régi app nem tud vele beszélni; most még ingyen van, mert nincs kint app.
- ⭐ **Elveszett frissítés (lost update):** ha két művelet az egész sort írja vissza, a későbbi eltünteti a korábbi módosítását; ezért csak a változott oszlopot írjuk.
- **Táblamódosító migráció (`ALTER TABLE`):** a már kint lévő táblát új migráció bővíti, a régi fájlhoz nem nyúlunk.
- **Karakterpár (surrogate pair):** az emoji a Kotlinban két karakter, ezért vágásnál figyelni kell, hogy ne maradjon belőle fél.

### App (`app-recipes-ui`)

- ⭐ **ViewModel és `StateFlow`:** a ViewModel tartja a képernyő állapotát, amely túléli az elforgatást, a felület pedig a `StateFlow` minden új értékére újrarajzolódik.
- ⭐ **MVI (State, Action, Event):** a képernyő csak műveletet küld és állapotot kap, így az adat egy irányba folyik és könnyen tesztelhető.
- ⭐ **Egyszeri esemény:** ami csak egyszer történhet meg, például a visszalépés törlés után, nem az állapotban van, hanem egy `Channel`-en érkezik.
- ⭐ **Lazy lista (`LazyColumn`):** csak a látható sorokat építi fel, a stabil kulcs pedig megmondja, melyik sor melyik recept.
- ⭐ **Navigáció paraméterrel:** az útvonal csak a recept azonosítóját viszi, a receptet a megnyitott képernyő tölti be.
- ⭐ **Test double (fake):** a teszt valódi repository helyett egy irányítható másolatot kap, amely kérésre vár vagy hibázik.

### App (`app-recipes-form`)

- ⭐ **`TextFieldState`:** a beviteli mező szövege és kurzora egy külön objektumban él, így nincs késés a gépelés és az állapot között.
- ⭐ **Snapshot state és `derivedStateOf`:** a Compose megjegyzi, melyik állapotot olvasta a képernyő, és csak akkor rajzol újra, ha az változott; a hibák ezért maguktól követik a gépelést.
- **Fókusz és `BringIntoViewRequester`:** kódból tesszük a kurzort egy mezőbe, vagy görgetünk egy elemhez.
- **Vissza-kezelés (`NavigationBackHandler`):** a képernyő elkapja a vissza gombot és az iOS-es visszahúzást, ha előbb kérdeznie kell.
- **`movableContentOf`:** a képernyő megtartja az állapotát akkor is, ha a kerete kicserélődik körülötte, például eltűnik az alsó sáv.

### App (`app-recipes-picker`)

- ⭐ **Adaptív felület:** ugyanaz a komponens az ablak szélességétől függően más formát vesz fel, telefonon alsó lap, tableten középső kártya.
- **`WindowInsets` (ablakszegélyek):** a rendszersávok és a billentyűzet helye; amit egy külső elem már kihagyott, azt a belső nem hagyja ki még egyszer.
- **Egyedi mérés (`Modifier.layout`):** mi döntjük el, mekkora legyen egy elem; így nem ugrál a kártya, amikor a keresés rövidíti a listát.
- **Állapot kiemelése (state hoisting):** az állapotot feljebb tartjuk, így megmarad, ha alatta kicserélődik a felület.

### App (`app-planner-week`)

- ⭐ **Származtatott állapot tiszta függvénnyel:** a tervből egyszerű Kotlin függvény számolja ki a hét napot és a változatosságot, ezért képernyő nélkül is tesztelhető.
- ⭐ **Kié az óra:** a „ma” a szervertől jön, mert a telefon órája vagy időzónája eltérhet.
- **Beágyazott navigációs gráf:** ugyanaz a receptképernyő két fülben is benne van, és mindkettőnek saját visszalépési sora van.
- **Szemantika egyesítése (`clearAndSetSemantics`):** a képernyőolvasó egy sort egyetlen mondatként olvas fel, a rajzolt részletek nélkül.
- **Tördelő elrendezés (`FlowRow`):** ami nagy betűnél nem fér ki egy sorba, a következőben folytatódik.

### App (`app-shopping-ui`)

- ⭐ **Optimista frissítés:** a pipa rögtön megjelenik, a mentés a háttérben fut, és hiba esetén visszavonjuk.
- ⭐ **Versenyhelyzet az appban:** egy korábban indult betöltés régebbi adattal érkezhet meg, ezért nem írhatja felül a közben mentett pipát.
- **`Mutex`:** egyszerre csak egy korutint enged tovább, így egy tétel gyors ki-be pipálása sorrendben mentődik.
- **Toast (Snackbar):** rövid üzenet, amely magától eltűnik; olyan hibához való, amelyik nem állítja meg a felhasználót.

### App (`app-household-ui`)

- ⭐ **`expect` / `actual`:** a közös kód csak megnevezi, mire van szüksége (kamera, engedély), és mindkét platform a saját módján valósítja meg.
- ⭐ **Futásidejű engedély:** a kamerát használat előtt kell elkérni, és az appnak elutasítás után is működnie kell.
- ⭐ **Eredmény visszaadása képernyők között (`SavedStateHandle`):** a beolvasó a kódot az őt megnyitó képernyőnél hagyja, amely visszatéréskor kiolvassa.
- **Natív nézet a Compose-ban (`UIKitView`):** az iOS saját kameraképe a közös felületbe ágyazva jelenik meg.
- **Életciklushoz kötött erőforrás:** a kamera csak addig megy, amíg a képernyő látszik, különben melegít és más app nem kapja meg.
- **QR-kód hibajavítása:** a kódban tartalék adat van, ezért akkor is olvasható, ha a közepét kitakarja a logó.
- **Slot (tartalom paraméterként):** a képernyő kívülről kapja a kameraképet, így a teszt egy szöveget tesz a helyére.

### App (`app-auth-ui`)

- ⭐ **ID token (OpenID Connect):** a Google vagy az Apple aláírt igazolása arról, ki a felhasználó; az app ezt küldi majd a backendnek.
- ⭐ **Nonce:** egyszer használt véletlen szám, amelynek a hash-e bekerül a tokenbe, ezért egy ellopott token nem használható fel újra.
- ⭐ **Hash (SHA-256):** egyirányú ujjlenyomat; a szolgáltató csak ezt látja, az eredeti nonce-t nem.
- ⭐ **Munkamenet-kapu (session gate):** egyetlen helyen dől el, hogy a bejelentkezés vagy az app látszik, így a képernyőknek nem kell odanavigálniuk.
- **`ViewModelStore`:** a ViewModelek tárolója; kijelentkezéskor kiürítjük, hogy a következő felhasználó ne lássa az előző adatait.
- **Swift-híd:** a Kotlin egy interfészt ír le, a Swift kód megvalósítja, így egy csak Swiftből hívható SDK is használható.

### App (`app-notifications-ui`)

- ⭐ **Push értesítés útja (FCM, APNs):** a backend a Firebase-nek küldi az üzenetet, az továbbítja a telefonnak (iOS-en az Apple APNs szolgáltatásán át), ezért akkor is megérkezik, ha az app nem fut.
- ⭐ **Futásidejű engedély előzetes magyarázattal:** a rendszer csak egyszer kérdez, ezért előbb az app mondja el, mire kell az engedély.
- ⭐ **Optimista frissítés:** a kapcsoló azonnal átáll, a mentés a háttérben fut, hiba esetén visszaáll.
- **`Mutex` korutinok között:** a mentések sorban, egymás után futnak, így biztosan a legutolsó módosítás marad meg.
- **`NonCancellable`:** a már elindult mentés akkor is befejeződik, ha a felhasználó közben elhagyja a képernyőt.
- **Conflated csatorna:** egyetlen elemet őriz meg, amíg valaki ki nem olvassa; így várja meg az értesítésre koppintás a bejelentkezést.
- **Értesítési csatorna (Android):** az értesítések fajtánként külön kapcsolhatók a telefon beállításaiban.

### App (`app-planner-history`)

- ⭐ **`derivedStateOf`:** a gyorsan változó görgetési állapotból egy ritkán változó értéket számol, így a fejléc csak akkor rajzolódik újra, amikor másik nap lesz az első.
- ⭐ **Stabil kulcs a `LazyColumn`-ban:** a lista a kulcsa alapján tartja a helyén az első látható elemet, ezért az új napok beszúrása nem ugrasztja el a képet.
- ⭐ **Visszacsatolás az elrendezésben:** ha egy elem magassága attól függ, mennyi hely jut a listának, a lista helye pedig az elem magasságától, a két állapot végtelenül váltogathatja egymást; ezért a fejléc magassága nem csökkenhet.
- **Lapozás dátum szerint:** nem oldalszámot kérünk, hanem egy dátumtól dátumig tartó szakaszt, így közben beszúrt adat sem tolja el az oldalakat.

### App (`app-recipes-tablet`)

- ⭐ **Adaptív elrendezés (list-detail):** ugyanaz a két képernyő telefonon egymás után, tableten egymás mellett látszik; a rendelkezésre álló hely dönt, nem az eszköz típusa.
- ⭐ **`CompositionLocal`:** egy fent kiszámolt értéket (van-e hely két panelnek) minden lentebbi képernyő elér, anélkül hogy paraméterként végigadnánk.
- ⭐ **`ViewModelStoreOwner` panelenként:** a megnyitott receptnek saját ViewModel-tárolója van, amely a panel bezárásakor kiürül, így a következő recept tiszta állapottal indul.
- **`movableContentOf`:** a képernyők megőrzik az állapotukat, amikor átméretezéskor máshová kerülnek az elrendezésben.
- **Betűméret és hely:** nagyobb betűnél ugyanaz a szélesség kevesebbet ér, ezért a helyet a betűmérettel osztjuk.
