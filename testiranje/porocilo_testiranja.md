# Poročilo o testiranju

Poročilo opisuje enotne (unit) teste zaledja aplikacije Stroški App, ki smo jih dodali za funkcionalnosti iz uporabniških zgodb druge različice ([user-stories_v2.md](../docs/user-stories_v2.md)).

## Člani skupine in odgovornosti

| Član | Funkcionalnost | Testni razredi |
|---|---|---|
| Samuel Perovšek | Registracija, prijava in odjava (US3, US4) | `UporabnikServiceTest`, `PrijavaInterceptorTest` |
| Jure Završnik | Upravljanje kategorij (US6a, US6b) | `KategorijaControllerTest` |

## Orodja in zagon

- **JUnit 5 (Jupiter)** – ogrodje za teste, vključno s parametriziranimi testi (`junit-jupiter-params`).
- **Mockito** – nadomestni objekti (mocki) za repozitorije in servise, zato enotni testi ne potrebujejo baze.
- **Spring Test** – `MockHttpServletRequest` in `MockHttpServletResponse` za testiranje interceptorja brez zagona strežnika.

Vse odvisnosti prinese `spring-boot-starter-webmvc-test`, ki je že v `pom.xml`.

Zagon vseh testov (v mapi `backend`):

```bash
./mvnw test            # Linux / macOS
.\mvnw.cmd test        # Windows
```

Zagon samo testov za registracijo in prijavo:

```bash
./mvnw test -Dtest="UporabnikServiceTest,PrijavaInterceptorTest"
```

## Struktura testov

Testi so v `backend/src/test/java` in sledijo paketom produkcijske kode, zato je iz poti jasno, kateri razred testirajo:

```
backend/src/test/java/jar/
├── config/
│   └── PrijavaInterceptorTest.java      preverjanje žetona pred zahtevami na /api/** (US4)
├── service/
│   ├── UporabnikServiceTest.java        registracija, prijava, zaklep računa, seje (US3, US4)
│   └── PregledProracunaTest.java        izračun stanja proračuna (US1, že obstoječi testi)
├── controller/
│   ├── KategorijaControllerTest.java    urejanje in brisanje kategorij (US6a, US6b)
│   └── PrijavaInLastniStroskiTest.java  integracijski testi API-ja (US3–US5, že obstoječi testi)
└── BackendApplicationTests.java         preveri, da se aplikacija zažene
```

Znotraj razreda `UporabnikServiceTest` so testi z anotacijo `@Nested` razdeljeni v skupine *Registracija*, *Prijava*, *Zaklep računa* in *Seja in odjava*, vsak test pa ima z `@DisplayName` opisano ime v slovenščini, ki se izpiše v IDE-ju in v poročilu Mavena.

### Uporabljene anotacije

| Anotacija | Namen |
|---|---|
| `@Test` | označi navaden testni primer |
| `@ParameterizedTest` | isti test se izvede za več vhodnih podatkov |
| `@MethodSource`, `@CsvSource`, `@ValueSource`, `@NullAndEmptySource` | viri podatkov za parametrizirane teste |
| `@DisplayName` | berljivo ime testa ali skupine testov |
| `@Nested` | združevanje povezanih testov v podskupine |
| `@BeforeEach` | priprava svežega stanja pred vsakim testom |
| `@ExtendWith(MockitoExtension.class)` | vključi Mockito v JUnit 5 |
| `@Mock`, `@InjectMocks` | ustvarjanje mockov in vstavljanje v testirani razred |

## Opis testov – Samuel Perovšek (registracija in prijava)

Testiran je razred `UporabnikService`, ki vsebuje vso poslovno logiko registracije in prijave, ter `PrijavaInterceptor`, ki varuje vse ostale API-je. Repozitoriji so nadomeščeni z mocki, ura pa je nastavljena na fiksen trenutek (`Clock.fixed`), zato so testi z zaklepom in potekom seje ponovljivi in ne čakajo dejanskih 15 minut ali 8 ur.

Skupaj je **22 testnih metod**, ki se zaradi parametrizacije izvedejo kot **42 testnih primerov**.

### UporabnikServiceTest – Registracija (US3)

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Veljavni podatki: račun se shrani z vlogo UPORABNIK in zgoščenim geslom | pozitiven | Uporabnik se shrani, e-pošta z malimi črkami, vloga `UPORABNIK`, geslo je BCrypt zgostitev in ne čisto besedilo. |
| Presledki na začetku in koncu imena ter e-pošte se odstranijo | pozitiven | Vnos `"  ana  "` se shrani kot `"ana"`. |
| Neveljavni podatki: račun se ne ustvari (parametriziran, 9 primerov) | negativen | Prazno ali prekratko ime, ime s šumniki, prazna ali neveljavna e-pošta, prekratko geslo, geslo iz samih presledkov, neujemajoča ali manjkajoča ponovitev gesla. Za vsak primer preveri sporočilo pri pravem polju in da se v bazo nič ne zapiše. |
| Več napačnih polj: vse napake se vrnejo naenkrat | negativen | Uporabnik vidi vse napake hkrati, ne le prve. |
| Zasedeno uporabniško ime (ne glede na velike črke) | negativen | Vrne »Uporabniško ime je že zasedeno«, račun se ne shrani. |
| Zasedena e-pošta | negativen | Vrne »E-poštni naslov je že v uporabi«, račun se ne shrani. |

### UporabnikServiceTest – Prijava (US4)

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Pravilno ime in geslo: vrne se žeton, nastane seja, ki velja 8 ur | pozitiven | Z `ArgumentCaptor` ujame shranjeno sejo in preveri žeton (43 znakov), uporabnika, vlogo in čas poteka. |
| Prijava z e-pošto | pozitiven | Uporabnik se poišče po e-pošti in ne po imenu. |
| Napačno geslo | negativen | Prijava ne uspe, števec neuspešnih prijav se poveča, seja ne nastane. |
| Neobstoječ uporabnik | negativen | Sporočilo je enako kot pri napačnem geslu, zato ne razkrije, ali račun obstaja. |
| Prazno ime ali geslo (parametriziran, 5 primerov) | negativen | Prazen niz, `null` in sami presledki vrnejo »Vnesite uporabniško ime in geslo«, baza se sploh ne kliče. |

### UporabnikServiceTest – Zaklep računa (US4, AC4)

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Po 5 napačnih geslih je račun zaklenjen 15 minut | negativen | Šesti poskus s pravilnim geslom vrne sporočilo o zaklepu, čas zaklepa je točno 15 minut. |
| Uspešna prijava ponastavi števec | pozitiven | Po 4 napakah in uspešni prijavi je števec spet 0, zato se štejejo le zaporedne napake. |
| Po preteku 15 minut se uporabnik spet lahko prijavi | mejni | Sekundo pred koncem zaklepa je račun še zaklenjen, točno ob koncu pa prijava uspe. |

### UporabnikServiceTest – Seja in odjava (US4, AC5)

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Veljaven žeton vrne prijavljenega uporabnika | pozitiven | Za veljavno sejo se vrne pravi uporabnik. |
| Potekel žeton ni veljaven, seja se izbriše | mejni | Seja, ki poteče točno zdaj, ni več veljavna in se odstrani iz baze. |
| Manjkajoč žeton (parametriziran, 3 primeri) | negativen | `null`, prazen niz in presledki pomenijo neprijavljenega uporabnika, baza se ne kliče. |
| Odjava izbriše sejo | pozitiven | Po odjavi se seja izbriše, zato žeton ni več veljaven. |

### PrijavaInterceptorTest (US4, AC6)

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Veljaven žeton: zahteva se nadaljuje | pozitiven | Interceptor spusti zahtevo in prijavljenega uporabnika shrani v atribut zahteve, kjer ga preberejo krmilniki. |
| Brez žetona: odgovor 401 | negativen | Status 401 in telo `{"napaka":"Prijava je potrebna"}`, zahteva se ustavi. |
| Zahteva OPTIONS gre skozi brez žetona | pozitiven | Brskalnikovo CORS preverjanje ne potrebuje prijave. |
| Branje žetona iz glave Authorization (parametriziran, 7 primerov) | pozitiven in negativen | `Bearer abc`, odvečni presledki, `bearer`/`BEARER` z drugačnimi črkami, napačna shema (`Basic`), glava brez sheme in manjkajoča glava. |

### Zakaj so ti testi pomembni

Registracija in prijava varujeta podatke vseh uporabnikov. Napaka v teh delih lahko pomeni, da se nekdo prijavi brez pravega gesla, da sporočila razkrijejo obstoječe račune, da zaklep ne deluje (ugibanje gesel) ali da do stroškov pride neprijavljen uporabnik. Ker so ta pravila zapisana v sprejemnih kriterijih US3 in US4, testi vsak kriterij preverijo samodejno ob vsakem zagonu `mvnw test`, tako da spremembe v kodi ne morejo neopazno porušiti varnosti.

## Opis testov – Jure Završnik (upravljanje kategorij)

Testiran je razred `KategorijaController`, ki izvaja urejanje (US6a) in brisanje (US6b) kategorij. Repozitorija (`KategorijaRepository`, `StrosekRepository`) sta nadomeščena z Mockito mocki, zato testi ne potrebujejo baze. Pred vsakim testom se ustvarijo nov kontroler, administrator in navaden uporabnik. Skupaj je **7 testov** v razredu `KategorijaControllerTest`. Uporabljene so anotacije `@Test`, `@BeforeEach` in `@DisplayName`.

| Test | Vrsta | Kaj preverja |
|---|---|---|
| Administrator uspešno preimenuje kategorijo (200) | pozitiven | Novo ime se shrani, presledki na začetku in koncu se odstranijo. |
| Prazno ime kategorije vrne 400 | negativen | Ime iz samih presledkov vrne sporočilo »Ime kategorije ne sme biti prazno«, `save` se ne kliče. |
| Navaden uporabnik ne more urejati kategorije (403) | negativen | Uporabnik z vlogo UPORABNIK je zavrnjen, `save` se ne kliče. |
| Urejanje neobstoječe kategorije (404) | negativen | Kategorija z neznanim id vrne 404, `save` se ne kliče. |
| Administrator izbriše neuporabljeno kategorijo (204) | pozitiven | Kategorija brez stroškov se izbriše (`deleteById` je poklican). |
| Kategorije, ki jo uporablja strošek, ni mogoče izbrisati (409) | negativen | Vrne sporočilo »Kategorije ni mogoče izbrisati, ker jo uporabljajo stroški«, `deleteById` se ne kliče. |
| Navaden uporabnik ne more brisati kategorije (403) | negativen | Uporabnik z vlogo UPORABNIK je zavrnjen, `deleteById` se ne kliče. |

**Zakaj so ti testi pomembni:** kategorije so skupne vsem uporabnikom, zato bi napaka pri omejitvi na administratorja omogočila, da navaden uporabnik preimenuje ali izbriše kategorije vseh. Pravilo, da se uporabljena kategorija ne sme izbrisati, varuje stroške pred izgubo povezave s kategorijo. Testi z `verify(..., never())` dokazujejo, da se pri zavrnjeni zahtevi v bazo ne zapiše nič.

## Analiza uspešnosti testov

Ob prvem zagonu novih testov za registracijo in prijavo so **4 testni primeri od 42 padli**. Vsi so pokazali dejanske napake v produkcijski kodi, ne napake v testih:

| # | Test, ki je padel | Napaka v kodi | Popravek |
|---|---|---|---|
| 1 | Registracija z geslom `"        "` (8 presledkov) | `UporabnikService.registriraj` je preverjal le `geslo.isEmpty()`, zato je bilo geslo iz samih presledkov sprejeto kot veljavno, saj ima 8 znakov. | Preverjanje spremenjeno v `geslo.isBlank()`, vrne se »Geslo je obvezno«. |
| 2 | Prijava z geslom `"   "` | `UporabnikService.prijavi` je tako geslo poslal v preverjanje gesla, kar se je štelo kot neuspešna prijava in povečalo števec za zaklep. Po sprejemnem kriteriju AC3 bi moralo vrniti »Vnesite uporabniško ime in geslo«. | Preverjanje spremenjeno v `geslo.isBlank()`. |
| 3, 4 | Glava `bearer abc` in `BEARER abc` | `PrijavaInterceptor.zetonIzZahteve` je uporabljal `startsWith("Bearer ")`, zato je zahtevo z drugače zapisano shemo zavrnil s 401. Po standardu HTTP (RFC 7235) ime sheme ni občutljivo na velike in male črke. | Primerjava zamenjana z `regionMatches(true, ...)`, ki ne loči velikih in malih črk. |

Po popravkih se vsi testi zaledja uspešno izvedejo:

| Testni razred | Testnih primerov | Uspešnih |
|---|---|---|
| `UporabnikServiceTest` | 32 | 32 |
| `PrijavaInterceptorTest` | 10 | 10 |
| `PregledProracunaTest` | 9 | 9 |
| `KategorijaControllerTest` | 7 | 7 |
| `PrijavaInLastniStroskiTest` | 7 | 7 |
| `BackendApplicationTests` | 1 | 1 |
| **Skupaj** | **66** | **66** |

### Analiza testov za upravljanje kategorij (Jure Završnik)

Vseh 7 testov za `KategorijaController` je uspelo že ob prvem zagonu, zato s temi testi ni bilo odkritih napak v kodi. Pri prvem poskusu zagona testi niso bili najdeni, ker je bila datoteka po pomoti shranjena s končnico `.jav` namesto `.java`. To je bila napaka pri poimenovanju, ne v kodi. Po preimenovanju so vsi testi uspešni. Pravilnost kode je bila pred tem preverjena tudi ročno s klici API in v uporabniškem vmesniku (glej `docs/user-stories_v2.md`).