# Scrum – Sprint 1: Statistika porabe (US7)

**Člani skupine:** Jure Završnik, Samuel Perovšek, Anže Pergar

**Agilna tabla:** [GitHub Project – Sprint 1](https://github.com/users/JureZavrsnik1/projects/1)

**Glavni issue:** [#28 US7 – Statistika porabe](https://github.com/JureZavrsnik1/stroski-app/issues/28)

## Kazalo
1. [Uporabniška zgodba](#uporabniška-zgodba)
2. [Sprejemni kriteriji](#sprejemni-kriteriji)
3. [Ocena EPIC](#ocena-epic)
4. [Naloge in GitHub Issues](#naloge-in-github-issues)
5. [Ocena zahtevnosti (planning poker)](#ocena-zahtevnosti-planning-poker)
6. [Podrobnosti implementacije](#podrobnosti-implementacije)
7. [Potek sprinta](#potek-sprinta)

## Uporabniška zgodba

**US7 – Statistika porabe**

**Zgodba:** Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.

- **Odgovorni člani:** Jure Završnik, Samuel Perovšek, Anže Pergar
- **Prioriteta:** srednja
- **GitHub Issue:** [#28](https://github.com/JureZavrsnik1/stroski-app/issues/28)

**Razlika od US1 (mesečni proračun):** US1 prikazuje porabo v enem mesecu v primerjavi s proračunom. US7 prikazuje porabo v poljubnem obdobju, deleže kategorij in spremembe med meseci, brez proračunov. Ponovno uporabi obstoječo poizvedbo `StrosekRepository.porabaPoKategorijah`.

## Sprejemni kriteriji

**AC1 – izbira obdobja**
- **Given:** uporabnik je prijavljen in odpre zavihek »Statistika«.
- **When:** izbere »Ta mesec«, »Zadnji 3 meseci«, »To leto« ali »Poljubno« in vnese začetni in končni datum.
- **Then:** prikažejo se skupna poraba (€), število stroškov in povprečna dnevna poraba (€) za izbrano obdobje. Obe meji obdobja sta vključeni.

**AC2 – poraba po kategorijah**
- **Given:** uporabnik ima v izbranem obdobju stroške v več kategorijah.
- **When:** odpre statistiko za to obdobje.
- **Then:** prikaže se poraba po kategorijah z zneskom (€) in deležem (%), razvrščena od največje porabe.

**AC3 – primerjava mesecev**
- **Given:** izbrano obdobje obsega več mesecev.
- **When:** uporabnik odpre statistiko.
- **Then:** prikaže se stolpčni graf porabe po mesecih (tudi meseci brez stroškov z 0 €) in sprememba glede na prejšnji mesec v %.

**AC4 – kategorija skozi mesece**
- **Given:** uporabnik je na statistiki in obdobje obsega več mesecev.
- **When:** pri grafu po mesecih izbere eno kategorijo.
- **Then:** graf prikaže porabo samo v tej kategoriji po mesecih.

**AC5 – prazno obdobje (scenarij napake)**
- **Given:** uporabnik v izbranem obdobju nima stroškov.
- **When:** odpre statistiko za to obdobje.
- **Then:** kartice prikažejo 0, namesto grafov se prikaže sporočilo »V izbranem obdobju ni stroškov«.

**AC6 – neveljavno obdobje (scenarij napake)**
- **Given:** uporabnik izbere »Poljubno«.
- **When:** vnese začetni datum, ki je po končnem, in klikne »Prikaži«.
- **Then:** strežnik vrne `400` z `{ "napaka": "Začetni datum ne sme biti po končnem" }`, sporočilo se prikaže pod izbiro obdobja.

**AC7 – lastni podatki**
- **Given:** »ana« in »bor« imata stroške v istem obdobju.
- **When:** »ana« odpre statistiko.
- **Then:** vsi zneski, deleži in grafi upoštevajo samo njene stroške.

## Ocena EPIC

Izbrani dimenziji: Expressive in Precise

Vsako prakso s priložene slike smo ocenili enkrat, za celotno specifikacijo (zgodba in AC1–AC7). Lestvica ocen:
- **1** – sploh se ne strinjam
- **2** – ne strinjam se
- **3** – niti se strinjam niti se ne strinjam
- **4** – strinjam se
- **5** – popolnoma se strinjam
- **–** – praksa za našo specifikacijo ni smiselna

Ocena EPIC: Samuel (E1, E2), Jure (E3, P1), Anže (P2)

### Expressive

| Praksa | Ocena | Utemeljitev                                                                                                     |
|---|-------|-----------------------------------------------------------------------------------------------------------------|
| E1.1 Explicit Clarification-Seeking | 3     | Nejasnosti med AC4 in AC5 niso definirane.                                                                      |
| E1.2 Quantified / Measurable Requirements | 3     | Pri AC3 in AC4 piše samo, da obdobje obsega več mesecev, kar ni dovolj natančno določeno.                         |
| E1.3 Bounded Vocabulary & Enumerated Definitions | 4     | AC5 pravi, da kartice prikažejo samo 0, ne pove, katere kartice.                                                  |
| E1.4 Normative & Structural Consistency | 5     | Oblika je pri vsakem AC enaka.                                                                                  |
| E1.5 Explicit Scope & Verification Boundaries | 4     | Pri AC3 ni jasno določeno, ali so mejni meseci šteti ali niso.                                                  |
| E2.1 Atomic Functional & Behavioral Statements | 5     | Zahteve so dobro razdeljene med AC, tako da noben AC nima več kot ene zahteve naenkrat.                         |
| E2.2 Singular Architecture & Design Facts | 5     | Med AC-ji ne pride do ponavljanja istih tehničnih in oblikovalskih odločitev.                                   |
| E2.3 Isolated Risk, Assumption, Edge-Case & Constraint Entries | 5     | Izjemni primeri in napake so opredeljeni vsak v svojem AC.                                                      |
| E2.4 Singular Definitional, Scenario & Relational Statements | 3     | Pri definiciji pride do prekrivanja med AC4 in AC5 v primeru, ko ima obdobje stroške, izbrana kategorija pa ne. |
| E2.5 Singular Security & Privacy Properties | 5     | Varnostne zahteve so definirane samo v enem AC.                                                                 |
| E3.1 Verification Criteria & Measurable Outcomes | 4 | Večina AC ima konkreten rezultat: AC6 natančno določa `400` in besedilo napake, AC5 »0« in sporočilo, AC3 prikaz 0 € za mesece brez stroškov. Manj merljivo je pri AC3 (»več mesecev«) in pri AC4, kjer ni zneskov. |
| E3.2 Verification Scenarios & Validation Methods | 4 | Vsak AC je zapisan kot Given/When/Then, zato je scenarij za test jasen. AC7 ima celo konkreten primer podatkov (»ana« in »bor«). Pri drugih AC niso podani testni podatki ali zneski. |
| E3.3 Comprehensive Verification Coverage | 3 | AC pokrivajo glavne funkcije, prazno obdobje (AC5), neveljavno obdobje (AC6) in lastne podatke (AC7). Ni pa scenarija za neprijavljenega uporabnika, za izbrano kategorijo brez stroškov in za mejne mesece pri AC3. |
| E3.4 Verification Completion & Readiness | 2 | Iz AC ni razvidno, kdaj je naloga končana, saj ni določeno, kateri testi morajo biti uspešni. Testi so omenjeni šele v razdelku Podrobnosti implementacije, ne pri kriterijih. |

### Precise

| Praksa | Ocena | Utemeljitev |
|---|---|---|
| P1.1 Declared Assumptions & Dependencies | 3 | AC1 zahteva prijavo, zgodba pove, da US7 ponovno uporabi poizvedbo `porabaPoKategorijah` iz US1. Predpostavke, da kategorije že obstajajo in da stroški pripadajo prijavljenemu uporabniku, pa niso zapisane kot ločena predpostavka. |
| P1.2 Explicit Constraint & Scope Boundaries | 4 | Obseg je jasen: zgodba pove, da US7 ne vsebuje proračunov (razlika od US1), AC1 določa, da sta obe meji obdobja vključeni. Ni pa določeno, kako se obravnavajo mejni meseci pri AC3 in kolikšno je največje obdobje. |
| P1.3 Requirement/Task-Level Dependency & Risk Traceability | 4 | Tabela nalog ima stolpec AC, zato je za vsako nalogo (T1–T9) vidno, kateri AC izpolnjuje. Odvisnosti med nalogami so opisane v razdelku Potek sprinta (najprej skelet T4). Tveganja pa niso izrecno navedena. |
| P1.4 Dependency Verification & Failure-Mode Handling | 2 | Obravnavani sta samo napaka pri obdobju (AC6) in prazno obdobje (AC5). Ni opisano, kaj se zgodi, če uporabnik ni prijavljen, če strežnik ni dosegljiv ali če `kategorijaId` ne obstaja. |
| P2.1 Functional and User Requirement Coverage | 4 | AC pokrivajo vse funkcije zgodbe: izbiro obdobja (AC1), porabo po kategorijah (AC2), primerjavo mesecev (AC3), izbiro kategorije (AC4), prazno obdobje (AC5), neveljavno obdobje (AC6) in lastne podatke (AC7). Manjka scenarij za neprijavljenega uporabnika. |
| P2.2 Exceptional Behavior & Scope Definition | 3 | Izjemna primera praznega (AC5) in neveljavnega obdobja (AC6) sta opredeljena. Ni pa določeno, kaj se zgodi z mesecem brez stroškov v izbrani kategoriji (AC4), s kategorijo brez porabe v obdobju (AC2) in z mejnimi meseci (AC3). |
| P2.3 Technical, Operational & Quality Constraints | 2 | AC določajo samo enoto (€). Zaokroževanje, največje obdobje, hitrost odziva in obnašanje pri veliko stroških niso določeni, zaokroževanje je opisano šele v razdelku Podrobnosti implementacije. |
| P2.4 Dependency & Delivery Planning | 4 | Naloge T1–T9 imajo oceno (SP), odgovornega člana in povezane AC, vrstni red dela je opisan v razdelku Potek sprinta (najprej skelet T4). Posamezne naloge nimajo datuma zaključka. |
| P2.5 Specification Completeness Management | 3 | Dokument ima jasno strukturo in ocenjuje svoje pomanjkljivosti (EPIC). Ni pa seznama odprtih vprašanj ali sledenja spremembam kriterijev, razen zgodovine v Gitu. |

### Ugotovitve

Kriteriji so strukturirani enotno (Given/When/Then) in vsak opisuje eno zahtevo, zato so dobri pri praksah E1.4 in E2.1–E2.5. Najbolj pomanjkljivi so pri tehničnih omejitvah (P2.3), definiciji zaključka (E3.4) in obravnavi napak odvisnosti (P1.4), kjer manjka opis neprijavljenega uporabnika in nedosegljivega strežnika. Predlogi izboljšav: določiti, kaj se zgodi z mesecem brez stroškov v izbrani kategoriji (AC4), našteti kartice pri AC5, natančneje opredeliti mejne mesece pri AC3 in dodati scenarij za neprijavljenega uporabnika.

## Naloge in GitHub Issues

| Issue | Naloga | Odgovoren | Ocena (SP) | AC |
|---|---|---|---|---|
| [#29](https://github.com/JureZavrsnik1/stroski-app/issues/29) | US7-T1 Endpoint za povzetek porabe v obdobju | Samuel Perovšek | 2 | AC1, AC6, AC7 |
| [#30](https://github.com/JureZavrsnik1/stroski-app/issues/30) | US7-T2 Endpoint za porabo po kategorijah z deleži | Anže Pergar | 3 | AC2, AC7 |
| [#31](https://github.com/JureZavrsnik1/stroski-app/issues/31) | US7-T3 Endpoint za porabo po mesecih | Jure Završnik | 5 | AC3, AC4, AC7 |
| [#32](https://github.com/JureZavrsnik1/stroski-app/issues/32) | US7-T4 Skelet statistike (controller in stran) | Samuel Perovšek | 2 | AC6 |
| [#33](https://github.com/JureZavrsnik1/stroski-app/issues/33) | US7-T5 Izbira obdobja in kartice povzetka | Samuel Perovšek | 3 | AC1, AC5 |
| [#34](https://github.com/JureZavrsnik1/stroski-app/issues/34) | US7-T6 Graf porabe po kategorijah | Anže Pergar | 3 | AC2 |
| [#35](https://github.com/JureZavrsnik1/stroski-app/issues/35) | US7-T7 Graf porabe po mesecih in primerjava kategorije | Jure Završnik | 3 | AC3, AC4 |
| [#36](https://github.com/JureZavrsnik1/stroski-app/issues/36) | US7-T8 Dokument scrum_v1.md | Samuel Perovšek | 2 | – |
| [#37](https://github.com/JureZavrsnik1/stroski-app/issues/37) | US7-T9 Razredni diagram in README za statistiko | Anže Pergar | 2 | – |
| | **Skupaj** | | **25** | |

**Delitev po članih:** vsak član ima en zaokrožen del zgodbe od zaledja do vmesnika.

| Član | Naloge | Del zgodbe |
|---|---|---|
| Samuel Perovšek | T1, T4, T5, T8 | skelet, povzetek obdobja in izbira obdobja, dokument Scrum |
| Jure Završnik | T3, T7 | poraba po mesecih in primerjava kategorije |
| Anže Pergar | T2, T6, T9 | poraba po kategorijah, razredni diagram in README |

## Ocena zahtevnosti (planning poker)

Enota: **story points (SP)**, karte 1, 2, 3, 5, 8, 13. Referenčna naloga: preprost GET endpoint brez dodatne logike = 2 SP.

| Naloga | 1. krog (Samuel / Jure / Anže) | Končna ocena |
|---|---|---|
| T1 | 2 / 3 / 2 | 2 |
| T2 | 5 / 0* / 2 | 3 |
| T3 | 2 / 5 / 3 | 5 |
| T4 | 2 / 3 / 2 | 2 |
| T5 | 3 / 3 / 5 | 3 |
| T6 | 2 / 3 / 3 | 3 |
| T7 | 3 / 3 / 3 | 3 |
| T8 | 1 / 1 / 2 | 2 |
| T9 | 2 / 1 / 2 | 2 |

**Opombe k ocenjevanju:**
- **T2:** Jure je v prvem krogu pomotoma izbral karto 0, mislil je 3. Po pogovoru je končna ocena 3.
- **T3:** ocene so se razlikovale (2, 3, 5). Jure je pojasnil, da je naloga obsežnejša, zato smo se dogovorili za 5. Nalogo je nato prevzel Jure, ker jo je ocenil kot najzahtevnejšo.
- **T8:** dva člana sta glasovala 1. Po pogovoru smo se dogovorili za 2, ker dokument vsebuje tudi oceno EPIC, pri kateri sodeluje celotna ekipa.
- **T4–T7, T9:** ocene so bile blizu, zato drugi krog ni bil potreben. Za T4–T9 ni posnetkov, ker se je preizkusna doba strani iztekla.

**Posnetki glasovanja (planningpokeronline.com):**

| T1 | T2 | T3 |
|---|---|---|
| ![Planning poker T1](slike/planning-poker-T1.png) | ![Planning poker T2](slike/planning-poker-T2.png) | ![Planning poker T3](slike/planning-poker-T3.png) |

## Podrobnosti implementacije

### Zaledni del

Vsi endpointi so v `StatistikaController` na `/api/statistika` in zahtevajo prijavo (glava `Authorization: Bearer <žeton>`). Parametra `od` in `do` sta v obliki `LLLL-MM-DD`, obe meji sta vključeni.

| Endpoint | Naloga | Odgovor |
|---|---|---|
| `GET /api/statistika/povzetek?od&do` | T1 | `{ od, do, skupaj, steviloStroskov, povprecjeNaDan }` |
| `GET /api/statistika/kategorije?od&do` | T2 | `[{ kategorijaId, kategorija, znesek, delez }]`, razvrščeno od največjega zneska |
| `GET /api/statistika/po-mesecih?od&do&kategorijaId` | T3 | `[{ leto, mesec, skupaj, sprememba }]`, vsak mesec v obdobju (tudi mesec brez stroškov z 0); `kategorijaId` je neobvezen; `sprememba` je `null` za prvi mesec in ko je prejšnji mesec 0 |

**Skupno preverjanje obdobja (T4):** razred `Obdobje` (record) ob ustvarjanju preveri datuma in vrže `NeveljavnoObdobjeException`. `StatistikaController` jo pretvori v `400 { "napaka": "…" }`:
- manjkajoč datum → »Začetni in končni datum sta obvezna«,
- začetni datum po končnem → »Začetni datum ne sme biti po končnem«,
- napačna oblika datuma → »Datum mora biti v obliki LLLL-MM-DD«.

**Izračuni:** razred `IzracunStatistike` vsebuje izračune brez dostopa do baze, zato jih je mogoče enotno testirati:
- `povzetek` (T1): povprečje na dan = skupaj / število dni v obdobju (`Obdobje.steviloDni()`), zaokroženo na 2 decimalki,
- deleži po kategorijah (T2): delež = znesek / skupaj × 100, zaokrožen na 1 decimalko,
- sprememba po mesecih (T3): (znesek − prejšnji) / prejšnji × 100, zaokrožena na 1 decimalko.

**Poizvedbe:** `StrosekRepository.povzetekObdobja` (T1) vrne vsoto in število stroškov uporabnika v obdobju. T2 ponovno uporabi `porabaPoKategorijah`, T3 doda poizvedbo za vsote po mesecih. Vse poizvedbe filtrirajo po id prijavljenega uporabnika (AC7).

**Testi:** `ObdobjeTest`, `IzracunStatistikeTest` (enotni testi izračunov), `PorabaPoMesecihTest` (enotni testi porabe po mesecih in spremembe v %) in `StatistikaControllerTest` (integracijski testi z bazo H2: meje obdobja, lastni podatki, prazno in neveljavno obdobje, brez prijave).

### Čelni del

- `Zavihki.jsx`: zavihka »Stroški« in »Statistika«. Obstoječa stran s stroški (`App.jsx`) ostane nespremenjena.
- `Statistika.jsx` (T4, T5): izbira obdobja (ta mesec, zadnji 3 meseci, to leto, poljubno), kartice povzetka, sporočilo za prazno obdobje in prikaz napake strežnika. Izbrano obdobje poda grafoma.
- Graf po mesecih (T7): komponenta `PorabaPoMesecih.jsx` s stolpci iz navadnih HTML/CSS elementov (brez knjižnice), z izbirnikom kategorije in prikazom spremembe v %.
- Graf po kategorijah (T6): Tortni graf prikazuje delež porabe po drugačnih kategorijah. Pod grafom je tudi legenda s stolpci Kategorija, Znesek in delež. Oboje se samo posodobi ob spremembi obdobja in deležev.
- `oblika.js`: skupne funkcije za prikaz zneskov (`evri`), datumov (`prikazDatuma`) in izračun obdobij (`obdobjeZaIzbiro`).

## Potek sprinta

- **Trajanje:** od 14. 12. 2026 do naslednjega termina vaj.
- **Tabla:** stolpci *Todo*, *In Progress* in *Done*. Član kartico premakne v *In Progress*, ko začne z nalogo. Ob združitvi pull requesta z `Closes #…` se issue zapre in kartica samodejno premakne v *Done*.
- **Veje:** vsaka naloga ima svojo vejo (`feature/statistika-…`) in pull request v `main`, ki ga pregleda drug član.
- **Dogovor:** najprej skelet (T4), nato vzporedno endpointi (T1–T3) in vmesnik (T5–T7) po dogovorjenih oblikah odgovorov API.