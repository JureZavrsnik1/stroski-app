# Stroški App

Spletna aplikacija za spremljanje osebnih stroškov: uporabnik zapisuje stroške, jih razvršča v kategorije ter jih išče, filtrira in pregleduje po straneh.

**Člani skupine:** Jure Završnik, Samuel Perovsek

## Kazalo
1. [Vizija](#vizija)
2. [Opis rešitve](#opis-rešitve)
3. [Ključne funkcionalnosti](#ključne-funkcionalnosti)
4. [Obseg rešitve in omejitve](#obseg-rešitve-in-omejitve)
5. [Besednjak](#besednjak)
6. [Diagram primerov uporabe](#diagram-primerov-uporabe)
7. [Razredni diagram](#razredni-diagram)
8. [O projektu](#o-projektu)
9. [Uporabljene tehnologije](#uporabljene-tehnologije)
10. [Struktura projekta](#struktura-projekta)
11. [Navodila za nameščanje in zagon](#navodila-za-nameščanje-in-zagon)
12. [Navodila za razvijalce](#navodila-za-razvijalce)
13. [Standardi kodiranja](#standardi-kodiranja)
14. [Testiranje](#testiranje)

## Vizija

### Opis rešitve

Mnogi posamezniki, predvsem študenti in mladi, ki se šele osamosvajajo, nimajo jasnega pregleda nad tem, koliko denarja porabijo in za kaj. Stroški se razpršijo med gotovino, kartico in spletne nakupe, zato je ob koncu meseca težko ugotoviti, kam je denar izginil. Obstoječe rešitve so pogosto preveč zapletene, plačljive ali vezane na banko.

Naša aplikacija **Stroški App** je preprosta spletna aplikacija za beleženje in pregled osebnih stroškov. Njen namen je uporabniku omogočiti, da v nekaj sekundah zabeleži strošek in kadarkoli dobi jasen pregled nad svojo porabo. Tako bo lažje prepoznal, kje porabi preveč, in bolj premišljeno upravljal svoj denar.

Aplikacija je namenjena predvsem **študentom in posameznikom**, ki želijo brez večjega truda spremljati svojo osebno porabo, ne potrebujejo pa zahtevnih računovodskih orodij.

V aplikaciji nastopata dve vlogi: **uporabnik**, ki beleži in pregleduje svoje stroške, ter **administrator**, ki upravlja kategorije stroškov, ki so na voljo vsem uporabnikom.

Vsak strošek ima naziv, znesek, datum, kategorijo in neobvezno opombo. Uporabnik stroške razvršča v kategorije (npr. hrana, prevoz, stanovanje, zabava), kar mu omogoča pregled porabe po področjih.

### Ključne funkcionalnosti

- **Dodajanje stroška** – hiter vnos novega stroška z nazivom, zneskom, datumom, kategorijo in opombo.
- **Urejanje in brisanje stroškov** – popravek napačno vnesenega ali odstranitev nepotrebnega stroška.
- **Seznam stroškov** – pregleden prikaz vseh zabeleženih stroškov.
- **Iskanje in filtriranje** – iskanje po nazivu ter filtriranje po kategoriji in časovnem obdobju.
- **Razvrščanje in paginacija** – razvrščanje po datumu, znesku ali nazivu ter prikaz po straneh, kar ohranja preglednost tudi pri večjem številu vnosov.
- **Upravljanje kategorij (administrator)** – administrator dodaja, ureja in briše kategorije stroškov, uporabnik pa jih le izbira pri vnosu stroška.
- **Pregled porabe** – prikaz skupne porabe v izbranem obdobju in po kategorijah.

### Obseg rešitve in omejitve

**Obseg rešitve:**

- Aplikacija je namenjena beleženju osebnih stroškov; vsak uporabnik ima svoj račun ter vidi in ureja le svoje stroške.
- Deluje kot spletna aplikacija v brskalniku.
- Vsi podatki se vnašajo ročno.
- Zajema osnovno upravljanje stroškov in kategorij ter enostavne preglede porabe.

**Omejitve:**

- Aplikacija **ni povezana z bančnimi računi**, zato se transakcije ne uvažajo samodejno.
- Podpira le eno valuto (EUR), pretvorbe med valutami ni.
- Ne podpira deljenja stroškov med več uporabniki (npr. skupni stroški sostanovalcev).
- Ne vsebuje naprednih finančnih funkcij, kot so napovedi porabe, investicije ali davčni izračuni.
- Ni samostojne mobilne aplikacije – dostop je mogoč le prek brskalnika.
- Ker gre za študijski projekt, aplikacija ni namenjena produkcijski uporabi z večjim številom uporabnikov.

## Besednjak

| Izraz | Razlaga |
|---|---|
| **Strošek** | Posamezen zabeležen izdatek uporabnika. Vsebuje naziv, znesek, datum, kategorijo in neobvezno opombo. |
| **Znesek** | Vrednost stroška v evrih (EUR). |
| **Datum stroška** | Dan, ko je strošek nastal (ne nujno dan, ko je bil vnesen v aplikacijo). |
| **Opomba** | Neobvezno dodatno besedilo, s katerim uporabnik podrobneje opiše strošek. |
| **Kategorija** | Skupina, v katero uporabnik razvrsti strošek glede na področje porabe (npr. hrana, prevoz, stanovanje, zabava). Vsak strošek pripada natanko eni kategoriji. |
| **Obdobje** | Časovni razpon (od–do), za katerega uporabnik želi videti stroške ali porabo, npr. tekoči mesec. |
| **Poraba** | Seštevek zneskov vseh stroškov v izbranem obdobju. |
| **Poraba po kategorijah** | Prikaz porabe, razdeljene glede na kategorije, iz katerega je razvidno, na katerem področju uporabnik porabi največ. |
| **Pregled porabe** | Del aplikacije, kjer uporabnik vidi skupno porabo in porabo po kategorijah za izbrano obdobje. |
| **Administrator** | Uporabnik z dodatnimi pravicami, ki upravlja kategorije stroškov (dodajanje, urejanje in brisanje kategorij), ki so na voljo vsem uporabnikom. |

## Diagram primerov uporabe

![Diagram primerov uporabe](docs/diagram-primerov-uporabe.png)

Podrobni opisi primerov uporabe: [docs/primeri-uporabe.md](docs/primeri-uporabe.md)

Uporabniške zgodbe s sprejemnimi kriteriji: [docs/user-stories.md](docs/user-stories.md)

Uporabniške zgodbe, druga različica (registracija, prijava, lastni podatki, upravljanje kategorij): [docs/user-stories_v2.md](docs/user-stories_v2.md)

## Razredni diagram

![Razredni diagram](docs/razredni-diagram.png)

Dopolnjen razredni diagram z mesečnim proračunom (US1) ter registracijo in prijavo (US3, US4). Izvorna koda je tudi v [docs/razredni-diagram.mmd](docs/razredni-diagram.mmd).

```mermaid
classDiagram
    class Uporabnik {
        -id: Long
        -uporabniskoIme: String
        -email: String
        -gesloHash: String
        -vloga: String
        -neuspesnePrijave: int
        -zaklenjenDo: LocalDateTime
        +jeAdministrator() boolean
    }
    class Seja {
        -zeton: String
        -ustvarjena: LocalDateTime
        -poteceOb: LocalDateTime
        +jePotekla(zdaj: LocalDateTime) boolean
    }
    class UporabnikService {
        +registriraj(zahteva: RegistracijaZahteva) Uporabnik
        +prijavi(zahteva: PrijavaZahteva) PrijavaOdgovor
        +odjavi(zeton: String) void
        +poisciPoZetonu(zeton: String) Optional~Uporabnik~
        -novZeton() String
    }
    class AuthController {
        +registriraj(zahteva: RegistracijaZahteva) ResponseEntity~Uporabnik~
        +prijavi(zahteva: PrijavaZahteva) PrijavaOdgovor
        +odjavi(zahteva: HttpServletRequest) ResponseEntity~Void~
        +jaz(uporabnik: Uporabnik) Uporabnik
    }
    class PrijavaInterceptor {
        +preHandle(zahteva: HttpServletRequest, odgovor: HttpServletResponse, handler: Object) boolean
        +zetonIzZahteve(zahteva: HttpServletRequest)$ String
    }
    class RegistracijaZahteva {
        <<record>>
        +uporabniskoIme: String
        +email: String
        +geslo: String
        +ponovitevGesla: String
    }
    class PrijavaZahteva {
        <<record>>
        +uporabniskoImeAliEmail: String
        +geslo: String
    }
    class PrijavaOdgovor {
        <<record>>
        +zeton: String
        +uporabniskoIme: String
        +vloga: String
    }
    class Administrator {
        +dodajKategorijo(kategorija: Kategorija) Kategorija
        +urediKategorijo(id: Long, naziv: String) Kategorija
        +izbrisiKategorijo(id: Long) void
    }
    class Strosek {
        -id: Long
        -naziv: String
        -opomba: String
        -znesek: double
        -datum: LocalDate
    }
    class Kategorija {
        -id: Long
        -naziv: String
    }
    class Proracun {
        -id: Long
        -znesek: double
        +getZnesek() double
        +setZnesek(znesek: double) void
    }
    class StrosekController {
        +createStrosek(strosek: Strosek) Strosek
        +pridobiVse() List~Strosek~
        +poisci(iskanje: String, kategorijaId: Long, stran: int, velikost: int, razvrsti: String, smer: String) Page~Strosek~
        +izvoziCsv(iskanje: String, kategorijaId: Long) ResponseEntity~String~
        +pridobiEnega(id: Long) ResponseEntity~Strosek~
        +posodobi(id: Long, novi: Strosek) ResponseEntity~Strosek~
        +izbrisi(id: Long) ResponseEntity~Void~
        +porabaPoKategorijah(od: LocalDate, do: LocalDate) Map~String, Double~
        -csvVrednost(vrednost: String) String
    }
    class KategorijaController {
        +createKategorija(kategorija: Kategorija) Kategorija
        +pridobiVse() List~Kategorija~
        +posodobi(id: Long, kategorija: Kategorija) Kategorija
        +izbrisi(id: Long) void
    }
    class ProracunController {
        +pridobiVse() List~Proracun~
        +nastavi(kategorijaId: Long, zahteva: ProracunZahteva) ResponseEntity~?~
        +odstrani(kategorijaId: Long) ResponseEntity~Void~
        +pregled(leto: int, mesec: int) ResponseEntity~?~
    }
    class ProracunZahteva {
        <<record>>
        +znesek: Double
    }
    class PregledProracuna {
        -MEJA_OPOZORILA: double = 0.8$
        +stanje(proracun: Double, poraba: double)$ StanjeProracuna
        +vrstica(kategorija: Kategorija, proracun: Double, poraba: double)$ PregledKategorije
        -zaokrozi(znesek: double)$ double
    }
    class PregledKategorije {
        <<record>>
        +kategorijaId: Long
        +kategorija: String
        +proracun: Double
        +poraba: double
        +odstotek: Integer
        +preostanek: Double
        +stanje: StanjeProracuna
    }
    class StanjeProracuna {
        <<enumeration>>
        V_REDU
        OPOZORILO
        PREKORACEN
        BREZ_PRORACUNA
    }
    class StatistikaController {
        -StrosekRepository strosekRepository
        -KategorijaRepository kategorijaRepository
        +povzetek(od: LocalDate, doDatuma: LocalDate, uporabnik: Uporabnik) PovzetekStatistike
        +poMesecih(od: LocalDate, doDatuma: LocalDate, kategorijaId: Long, uporabnik: Uporabnik) List~PorabaMeseca~
        +poKategorijah(od: LocalDate, doDatuma: LocalDate, uporabnik: Uporabnik) List~PorabaKategorije~
        +neveljavnoObdobje(napaka: NeveljavnoObdobjeException) ResponseEntity~Map~
        +napacnaOblikaDatuma() ResponseEntity~Map~
    }
    class PovzetekStatistike {
        <<record>>
        +od: LocalDate
        +doDatuma: LocalDate
        +skupaj: double
        +steviloStroskov: long
        +povprecjeNaDan: double
    }
    class PorabaMeseca {
        <<record>>
        +leto: int
        +mesec: int
        +skupaj: double
        +sprememba: Double
    }
    class PorabaKategorije {
        <<record>>
        +kategorijaId: Long
        +kategorija: String
        +znesek: double
        +delez: double
    }

    StrosekController ..> Strosek : uporablja
    Uporabnik <|-- Administrator
    Strosek "0..*" -- "1" Uporabnik : ima
    Strosek "0..*" --> "1" Kategorija : pripada
    Administrator ..> Kategorija : upravlja
    Uporabnik "1" -- "0..*" Proracun : nastavi
    Proracun "0..*" --> "1" Kategorija : velja za
    KategorijaController ..> Kategorija : uporablja
    ProracunController ..> Proracun : uporablja
    ProracunController ..> ProracunZahteva : prejme
    ProracunController ..> PregledProracuna : uporablja
    PregledProracuna ..> PregledKategorije : ustvari
    PregledProracuna ..> StanjeProracuna : doloci
    Seja "0..*" --> "1" Uporabnik : pripada
    AuthController ..> UporabnikService : uporablja
    AuthController ..> RegistracijaZahteva : prejme
    AuthController ..> PrijavaZahteva : prejme
    PrijavaInterceptor ..> UporabnikService : preveri zeton
    UporabnikService ..> Uporabnik : upravlja
    UporabnikService ..> Seja : ustvari
    UporabnikService ..> PrijavaOdgovor : ustvari
    StatistikaController ..> PovzetekStatistike : ustvari
    StatistikaController ..> PorabaMeseca : ustvari
    StatistikaController ..> PorabaKategorije : ustvari
    StatistikaController ..> Strosek : uporablja
    StatistikaController ..> Kategorija : uporablja
```

Diagram prikazuje strukturo aplikacije skupaj z vsemi funkcionalnostmi iz primerov uporabe (registracija, prijava, upravljanje kategorij, pregled porabe). Mesečni proračun po kategorijah (US1), registracija in prijava (US3, US4) ter lastni stroški in proračuni uporabnika (US5) so implementirani.

### Vloga razredov

- **Uporabnik** – predstavlja uporabnika aplikacije (uporabniško ime, e-pošta, zgoščeno geslo, vloga, število neuspešnih prijav in čas zaklepa). Vsak uporabnik ima svoje stroške in proračune.
- **Administrator** – poseben uporabnik (dedovanje), ki upravlja kategorije stroškov.
- **Strosek** – posamezen zabeležen izdatek (naziv, opomba, znesek, datum). Pripada natanko eni kategoriji.
- **Kategorija** – skupina, v katero se razvrščajo stroški (npr. hrana, prevoz).
- **StrosekController** – REST krmilnik, ki sprejema zahteve za stroške (dodajanje, pregled, iskanje, urejanje, brisanje, izvoz, poraba po kategorijah).
- **KategorijaController** – REST krmilnik za kategorije.
- **Proracun** – mesečni proračun za eno kategorijo (znesek v EUR). Vsaka kategorija ima največ en proračun, nastavi ga uporabnik.
- **ProracunZahteva** – podatkovni objekt (record) za telo zahteve, s katerim uporabnik pošlje nov znesek proračuna.
- **PregledKategorije** – podatkovni objekt (record) za eno vrstico pregleda proračuna: poraba v izbranem mesecu, proračun, odstotek, preostanek in stanje. Vsebuje izračunane podatke, ki jih v bazi ni.
- **StanjeProracuna** – naštevni tip s stanji proračuna: v redu (pod 80 %), opozorilo (80–100 %), prekoračen (nad 100 %) in brez proračuna.
- **PregledProracuna** – razred s poslovnimi pravili proračuna (izračun stanja, odstotka in preostanka). Ločen je od krmilnika in baze, zato ga je mogoče enotno testirati.
- **ProracunController** – REST krmilnik za nastavljanje, odstranjevanje in mesečni pregled proračunov.
- **Seja** – prijavna seja z naključnim žetonom, ki pripada enemu uporabniku in velja 8 ur.
- **UporabnikService** – poslovna logika registracije, prijave in odjave: preverjanje podatkov, zgoščevanje gesla (BCrypt), zaklep računa po 5 neuspešnih prijavah, ustvarjanje in preverjanje žetonov.
- **AuthController** – REST krmilnik `/api/auth` za registracijo, prijavo, odjavo in podatke prijavljenega uporabnika.
- **PrijavaInterceptor** – pred vsako zahtevo na `/api/**` (razen registracije in prijave) preveri žeton v glavi `Authorization` in prijavljenega uporabnika posreduje krmilnikom.
- **RegistracijaZahteva**, **PrijavaZahteva**, **PrijavaOdgovor** – podatkovni objekti (record) za telo zahtev registracije in prijave ter odgovor s prijavnim žetonom.
- **StatistikaController** - REST krmilnik `api/statistika` za statistiko porabe. Povzetek obdobja, porabo po mesecih in porabo po kategorijah z grafom.
- **PovzetekStatistike** - objekt za odgovor povzetka .
- **PorabaMeseca** - objekt za eno točko grafa porabe po mesecih.
- **PorabaKategorije** - objekt za eno vrstico porabe po kategorijah. 

### Ključne metode

- `poisci` (StrosekController) – vrne eno stran stroškov glede na iskanje po nazivu, filter po kategoriji, razvrščanje in paginacijo.
- `izvoziCsv` (StrosekController) – vrne vse stroške, ki ustrezajo iskanju in filtru, v obliki datoteke CSV.
- `porabaPoKategorijah` (StrosekController) – za izbrano obdobje sešteje porabo po kategorijah.
- `createStrosek`, `posodobi`, `izbrisi` (StrosekController) – dodajanje, urejanje in brisanje stroška.
- `registriraj` (UporabnikService) – preveri podatke in edinstvenost ter shrani račun z zgoščenim geslom.
- `prijavi` (UporabnikService) – preveri uporabniško ime ali e-pošto in geslo, vodi števec neuspešnih prijav in ob uspehu ustvari sejo z žetonom.
- `odjavi`, `poisciPoZetonu` (UporabnikService) – razveljavi žeton oziroma vrne uporabnika veljavne seje.
- `preHandle` (PrijavaInterceptor) – zavrne zahtevo brez veljavnega žetona s statusom 401.
- `dodajKategorijo`, `urediKategorijo`, `izbrisiKategorijo` (Administrator) – upravljanje kategorij.
- `nastavi` (ProracunController) – ustvari ali posodobi proračun kategorije; znesek, manjši ali enak 0, zavrne z napako 400, neobstoječo kategorijo z 404.
- `pregled` (ProracunController) – za izbrani mesec sešteje stroške po kategorijah, jih poveže s proračuni in za vsako kategorijo vrne PregledKategorije.
- `odstrani` (ProracunController) – odstrani proračun kategorije.
- `stanje` (PregledProracuna) – določi stanje proračuna glede na porabo (meja opozorila je 80 %).
- `vrstica` (PregledProracuna) – izračuna odstotek in preostanek ter ustvari PregledKategorije.
- `povzetek`, `poMesecih`,`poKategorijah`(IzracunStatistike)- funkcije iz StatistikaController - povzetek porabe za obdobja, poraba po mesecih in poraba po kategorijah.
- `porabaPoKategorijah`(StrosekRepository) - seštevanje zneskov po kategorijah.


### Povezave med razredi

- **Dedovanje:** Administrator podeduje od Uporabnika.
- **Asociacija:** Uporabnik ima več stroškov, Strosek pripada eni Kategoriji. Uporabnik nastavi več proračunov, Proracun velja za eno Kategorijo (vsak uporabnik ima za kategorijo največ en proračun). Seja pripada enemu Uporabniku.
- **Odvisnost:** kontrolerji uporabljajo Strosek, Kategorijo in Proracun, Administrator upravlja Kategorijo. ProracunController uporablja PregledProracuna, ta pa ustvari PregledKategorije in določi StanjeProracuna. AuthController in PrijavaInterceptor uporabljata UporabnikService, ta pa ustvari Sejo in PrijavaOdgovor. Statične metode so podčrtane.

## O projektu

Stroški App je namenjena posameznikom, ki želijo imeti pregled nad tem, koliko denarja porabijo in za kaj. Sestavljata jo zaledje (REST API) in ločen uporabniški vmesnik.

**Funkcionalnosti:**
- dodajanje, pregled, urejanje in brisanje stroškov (CRUD),
- dodajanje kategorij in dodeljevanje kategorije stroškom,
- iskanje stroškov po nazivu in filtriranje po kategoriji,
- paginacija (5 zapisov na stran) in razvrščanje po nazivu, znesku in datumu,
- izvoz stroškov v CSV (z upoštevanjem iskanja in filtra po kategoriji),
- statistika porabe,
- dokumentacija API-ja v Swaggerju.

## Uporabljene tehnologije

### Zaledje (backend)

| Tehnologija | Verzija |
|---|---|
| Java (JDK) | 25 |
| Spring Boot | 4.1.1 |
| Spring Data JPA (Hibernate) | prinese Spring Boot 4.1.1 |
| Spring Web MVC | prinese Spring Boot 4.1.1 |
| PostgreSQL | 18 |
| PostgreSQL JDBC gonilnik | prinese Spring Boot 4.1.1 |
| springdoc-openapi (Swagger UI) | 3.0.3 |
| Maven (Maven Wrapper, priložen v `backend/`) | prenese se samodejno |

### Frontend

| Tehnologija | Verzija |
|---|---|
| Node.js | 24.14.1 |
| npm | 11.11.0 |
| React | 19.2.8 |
| Vite | 8.3.0 |
| ESLint | 10.10.0 |

## Struktura projekta

```
stroski-app/
├── backend/                         Spring Boot zaledje
│   ├── pom.xml                      odvisnosti in nastavitve gradnje
│   ├── mvnw, mvnw.cmd               Maven Wrapper (zagon brez nameščenega Mavena)
│   ├── src/main/
│   │   ├── java/jar/
│   │   │   ├── controller/          REST krmilniki (StrosekController, KategorijaController)
│   │   │   ├── model/               entitete (Strosek, Kategorija)
│   │   │   ├── repository/          dostop do baze (JpaRepository, poizvedba za iskanje)
│   │   │   └── CorsConfig.java      dovoli zahteve s frontenda (localhost:5173)
│   │   └── resources/
│   │       └── application.properties   povezava z bazo in nastavitve
│   └── src/test/java/jar/           NOVO: enotni in integracijski testi zaledja
│       ├── config/                  PrijavaInterceptorTest
│       ├── controller/              KategorijaControllerTest, PrijavaInLastniStroskiTest
│       └── service/                 UporabnikServiceTest, PregledProracunaTest
├── frontend/                        React uporabniški vmesnik
│   ├── package.json                 odvisnosti in skripte
│   └── src/
│       ├── App.jsx                  glavna komponenta (obrazec, iskanje, tabela, paginacija)
│       └── App.css                  stili
├── docs/                            dokumentacija
│   ├── diagram-primerov-uporabe.png diagram primerov uporabe
│   ├── primeri-uporabe.md           podrobni opisi primerov uporabe
│   ├── razredni-diagram.png         razredni diagram
│   ├── razredni-diagram.mmd         izvorna koda razrednega diagrama (Mermaid)
│   ├── user-stories.md              uporabniške zgodbe in sprejemni kriteriji
│   └── user-stories_v2.md           uporabniške zgodbe, druga različica
├── postman/                         Postman zbirka za testiranje API-ja
├── testiranje/                      NOVO: poročilo o testiranju
│   └── porocilo_testiranja.md       opis enotnih testov, odgovornosti in analiza rezultatov
├── .gitignore
└── README.md
```

## Navodila za nameščanje in zagon

### Predpogoji

- **Git**
- **Java JDK 25** (preveri z `java -version`)
- **Node.js 24** z npm (preveri z `node -v`)
- **PostgreSQL 18** (priporočen je tudi pgAdmin)

Maven ni potreben, ker projekt vsebuje Maven Wrapper.

### 1. Prenos projekta

```bash
git clone https://github.com/JureZavrsnik1/stroski-app.git
cd stroski-app
```

### 2. Vzpostavitev baze

Ustvari prazno bazo z imenom `stroski` (v pgAdminu ali v `psql`):

```sql
CREATE DATABASE stroski;
```

Tabele ustvari Hibernate sam ob prvem zagonu zaledja (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Okoljske spremenljivke

Geslo za bazo ni v kodi. Zaledje ga prebere iz okoljske spremenljivke `DB_PASSWORD`. Nastavitve baze so v `backend/src/main/resources/application.properties` (baza `stroski`, uporabnik `postgres`, port `5432`).

**Windows (PowerShell):**
```powershell
setx DB_PASSWORD "tvoje_geslo"
```
Po nastavitvi zapri in znova odpri terminal (ali VS Code).

**Linux / macOS:**
```bash
export DB_PASSWORD="tvoje_geslo"
```

### 4. Zagon zaledja

```bash
cd backend
.\mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run          # Linux / macOS
```

- Zaledje: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

### 5. Zagon frontenda

V drugem terminalu:

```bash
cd frontend
npm install
npm run dev
```

Aplikacija je na http://localhost:5173. Zaledje mora teči hkrati. Frontend mora biti na portu 5173, ker zaledje (CORS) dovoli samo ta naslov.

### 6. Prijava in testi

- Ob prvem obisku se registrirajte in prijavite. Vsi API-ji razen `/api/auth/registracija` in `/api/auth/prijava` zahtevajo glavo `Authorization: Bearer <žeton>`. V Swagger UI žeton vnesete z gumbom **Authorize**.
- Stroški, vneseni pred uvedbo prijave, nimajo lastnika in se ne prikažejo. Proračuni se hranijo v novi tabeli `proracun_uporabnika`.
- Testi zaledja tečejo na vgrajeni bazi H2, zato PostgreSQL ni potreben: `.\mvnw.cmd test` (Windows) ali `./mvnw test`.

## Navodila za razvijalce

- Veja `main` vedno vsebuje delujočo kodo. Neposredno vanjo ne commitamo.
- Za vsako novo funkcionalnost ali popravek ustvari vejo (`feature/ime` ali `fix/ime`):
  ```bash
  git checkout -b feature/ime-funkcionalnosti
  ```
- Commite piši kratko, v povedni obliki, npr. `Dodaj iskanje po nazivu`.
- Pred pushem preveri, da se zaledje in frontend zaženeta.
- Vejo pošlji na GitHub in odpri **Pull Request** v `main`. Veja se združi po pregledu.
- V repozitorij ne dodajaj `node_modules/`, `target/`, gesel ali `.env` datotek.

## Standardi kodiranja

- **Java:** razredi `PascalCase`, metode in spremenljivke `camelCase`, paketi male črke. Razredi so razporejeni v pakete `controller`, `model`, `repository`. REST naslovi so oblike `/api/<vir>`, odgovori so JSON.
- **React:** komponente `PascalCase`, funkcije in spremenljivke `camelCase`. Uporabljamo funkcijske komponente s `useState` in `useEffect`. Kodo preverja ESLint (`npm run lint`).
- **Splošno:** jasna imena in kratki komentarji pri pomembnih delih kode. Zamik 4 presledki (Java), 2 presledka (JS, JSX, CSS).

## Testiranje

> **Novo:** dodana je mapa [`testiranje/`](testiranje/) s poročilom o testiranju [`porocilo_testiranja.md`](testiranje/porocilo_testiranja.md), enotni testi pa so v mapi `backend/src/test/java`.

Zaledje ima enotne teste (JUnit 5 in Mockito) in integracijske teste (Spring Boot, MockMvc). Testi tečejo na vgrajeni bazi H2, zato PostgreSQL za testiranje ni potreben.

| Testni razred | Kaj testira | Odgovoren |
|---|---|---|
| `service/UporabnikServiceTest` | registracija, prijava, zaklep računa, seje in odjava (US3, US4) | Samuel Perovšek |
| `config/PrijavaInterceptorTest` | dostop do API-ja samo s prijavnim žetonom (US4) | Samuel Perovšek |
| `service/PregledProracunaTest` | izračun stanja mesečnega proračuna (US1) | Samuel Perovšek |
| `controller/KategorijaControllerTest` | urejanje in brisanje kategorij, omejitev na administratorja (US6a, US6b) | Jure Završnik |
| `controller/PrijavaInLastniStroskiTest` | integracijski testi registracije, prijave in lastnih podatkov (US3–US5) | Samuel Perovšek |

Zagon vseh testov (v mapi `backend`):

```bash
./mvnw test            # Linux / macOS
.\mvnw.cmd test        # Windows
```

Podroben opis testov, uporabljenih anotacij in najdenih napak je v [poročilu o testiranju](testiranje/porocilo_testiranja.md).