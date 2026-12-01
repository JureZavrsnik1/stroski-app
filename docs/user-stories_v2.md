# Uporabniške zgodbe – druga različica

Funkcionalnosti: registracija, prijava in odjava, lastni stroški in proračuni (Samuel Perovšek), upravljanje kategorij (Jure Završnik)

Zgodbe izhajajo iz primerov uporabe PU1 (Registracija) in PU2 (Prijava) v [primeri-uporabe.md](primeri-uporabe.md) ter iz razrednega diagrama v README.

## US3 – Registracija

**Zgodba:** Kot nov uporabnik želim ustvariti uporabniški račun z uporabniškim imenom, e-poštnim naslovom in geslom, da lahko beležim in pregledujem svoje stroške.

- **Odgovoren član:** Samuel Perovšek
- **Prioriteta:** visoka
- **Ocena zahtevnosti:** 5
- **GitHub Issue:** [#10](https://github.com/JureZavrsnik1/stroski-app/issues/10)

### Sprejemni kriteriji

**AC1 – uspešna registracija**
- **Given:** uporabniško ime »ana« in e-poštni naslov »ana@mail.si« še nista v uporabi.
- **When:** uporabnik v obrazec za registracijo vnese uporabniško ime »ana«, e-pošto »ana@mail.si«, geslo »Geslo123« in enako ponovitev gesla ter klikne »Registriraj se«.
- **Then:** prikaže se sporočilo »Registracija je uspela. Zdaj se lahko prijavite.«, odpre se obrazec za prijavo, v bazi pa je shranjen nov račun z vlogo UPORABNIK in zgoščenim geslom (ne v čistem besedilu).

**AC2 – neveljavni podatki (scenarij napake)**
- **Given:** uporabnik je na obrazcu za registracijo.
- **When:** pusti katero od polj prazno, vnese e-pošto brez znaka @, geslo, krajše od 8 znakov, ali ponovitev gesla, ki se ne ujema z geslom, in klikne »Registriraj se«.
- **Then:** račun se ne ustvari, ob napačnem polju pa se prikaže ustrezno sporočilo, npr. »Geslo mora imeti vsaj 8 znakov« ali »Gesli se ne ujemata«.

**AC3 – zasedeno uporabniško ime ali e-pošta (scenarij napake)**
- **Given:** račun z uporabniškim imenom »ana« že obstaja.
- **When:** nov uporabnik se poskusi registrirati z uporabniškim imenom »ana« (ne glede na velike in male črke).
- **Then:** račun se ne ustvari in prikaže se sporočilo »Uporabniško ime je že zasedeno«. Enako velja za e-pošto s sporočilom »E-poštni naslov je že v uporabi«.

### Podrobnosti implementacije

**Poslovna pravila**
- Uporabniško ime: 3–30 znakov, dovoljene so črke brez šumnikov, številke ter znaki `.`, `_` in `-`. Edinstveno ne glede na velike in male črke.
- E-pošta: veljavna oblika (`ime@domena.si`), edinstvena ne glede na velike in male črke.
- Geslo: vsaj 8 znakov, ponovitev se mora ujemati. Shrani se le zgoščeno z BCrypt.
- Nov račun dobi vlogo `UPORABNIK`. Administratorja ni mogoče ustvariti z registracijo.

**Zaledni del**
- Entiteta `Uporabnik` (`id`, `uporabniskoIme`, `email`, `gesloHash`, `vloga`, `neuspesnePrijave`, `zaklenjenDo`) in `UporabnikRepository`.
- `UporabnikService.registriraj(zahteva)` preveri podatke, edinstvenost in shrani račun z geslom, zgoščenim z `BCryptPasswordEncoder` (odvisnost `spring-security-crypto`).
- `POST /api/auth/registracija` s telesom `{ uporabniskoIme, email, geslo, ponovitevGesla }`: `201` ob uspehu, `400` z `{ "napake": { polje: sporočilo } }` za neveljavne podatke, `409` za zasedeno ime ali e-pošto.
- Geslo se nikoli ne vrne v odgovoru (`gesloHash` je skrit pred JSON-om).
- Enotni testi v `UporabnikServiceTest`.

**Čelni del**
- Komponenta `Registracija.jsx` z obrazcem, preverjanjem vnosa pred pošiljanjem in prikazom napak, ki jih vrne strežnik.
- Po uspešni registraciji se prikaže obrazec za prijavo s sporočilom o uspehu.

---

## US4 – Prijava in odjava

**Zgodba:** Kot registriran uporabnik se želim prijaviti z uporabniškim imenom ali e-pošto in geslom ter se odjaviti, da do mojih podatkov dostopam le jaz.

- **Odgovoren član:** Samuel Perovšek
- **Prioriteta:** visoka
- **Ocena zahtevnosti:** 5
- **GitHub Issue:** [#11](https://github.com/JureZavrsnik1/stroski-app/issues/11)

### Sprejemni kriteriji

**AC1 – uspešna prijava**
- **Given:** uporabnik »ana« z geslom »Geslo123« je registriran.
- **When:** na obrazcu za prijavo vnese »ana« (ali »ana@mail.si«) in »Geslo123« ter klikne »Prijava«.
- **Then:** prikaže se glavna stran s stroški, v glavi je napis »Prijavljen: ana« in gumb »Odjava«. Prijava ostane veljavna tudi po osvežitvi strani.

**AC2 – napačni podatki (scenarij napake)**
- **Given:** uporabnik »ana« je registriran.
- **When:** vnese napačno geslo ali neobstoječe uporabniško ime in klikne »Prijava«.
- **Then:** prijava ne uspe in prikaže se sporočilo »Napačno uporabniško ime ali geslo«, ki ne razkrije, kateri podatek je napačen.

**AC3 – prazno polje (scenarij napake)**
- **Given:** uporabnik je na obrazcu za prijavo.
- **When:** pusti uporabniško ime ali geslo prazno in klikne »Prijava«.
- **Then:** zahteva se ne pošlje in prikaže se sporočilo »Vnesite uporabniško ime in geslo«.

**AC4 – zaklep po petih neuspešnih prijavah**
- **Given:** uporabnik »ana« se je petkrat zapored prijavil z napačnim geslom.
- **When:** se šestič poskusi prijaviti, tudi s pravilnim geslom.
- **Then:** prijava ne uspe in prikaže se sporočilo »Račun je zaradi preveč neuspešnih prijav začasno zaklenjen. Poskusite znova čez 15 minut.«

**AC5 – odjava**
- **Given:** uporabnik »ana« je prijavljen.
- **When:** klikne »Odjava«.
- **Then:** prikaže se obrazec za prijavo, prejšnji žeton pa ni več veljaven (zahteva z njim vrne `401`).

**AC6 – dostop brez prijave**
- **Given:** uporabnik ni prijavljen.
- **When:** pošlje zahtevo na katerikoli API razen registracije in prijave (npr. `GET /api/strosek`).
- **Then:** strežnik vrne `401` s sporočilom »Prijava je potrebna«, aplikacija pa prikaže obrazec za prijavo.

### Podrobnosti implementacije

**Poslovna pravila**
- Prijava je možna z uporabniškim imenom ali e-pošto (velike in male črke niso pomembne).
- Po 5 zaporednih neuspešnih prijavah se račun zaklene za 15 minut. Uspešna prijava števec ponastavi.
- Ob prijavi nastane prijavna seja z naključnim žetonom, ki velja 8 ur. Ob odjavi se seja izbriše.

**Zaledni del**
- Entiteta `Seja` (`zeton`, `uporabnik`, `ustvarjena`, `poteceOb`) in `SejaRepository`.
- `UporabnikService`: `prijavi(zahteva)`, `odjavi(zeton)`, `poisciPoZetonu(zeton)`.
- `AuthController`: `POST /api/auth/prijava` (`200` z `{ zeton, uporabniskoIme, vloga }`, `401` napačni podatki, `423` zaklenjen račun), `POST /api/auth/odjava` (`204`), `GET /api/auth/jaz` (podatki prijavljenega uporabnika).
- `PrijavaInterceptor` preveri glavo `Authorization: Bearer <žeton>` za vse poti `/api/**` razen registracije in prijave. Ob neveljavnem žetonu vrne `401`, sicer prijavljenega uporabnika shrani v zahtevo, kjer ga krmilniki preberejo.

**Čelni del**
- Komponenta `Prijava.jsx` z obrazcem in prikazom napak.
- Komponenta `Avtentikacija.jsx` hrani prijavljenega uporabnika, prikaže prijavo ali registracijo, dokler uporabnik ni prijavljen, in glavo z gumbom »Odjava«.
- `api.js` shrani žeton v `localStorage`, ga doda v glavo vsake zahteve in ob odgovoru `401` uporabnika odjavi.

---

## US5 – Lastni stroški in proračuni

**Zgodba:** Kot prijavljen uporabnik želim videti in urejati samo svoje stroške in proračune, da moji podatki ostanejo zasebni.

- **Odgovoren član:** Samuel Perovšek
- **Prioriteta:** visoka
- **Ocena zahtevnosti:** 3
- **GitHub Issue:** [#12](https://github.com/JureZavrsnik1/stroski-app/issues/12)

### Sprejemni kriteriji

**AC1 – nov strošek pripada prijavljenemu uporabniku**
- **Given:** uporabnik »ana« je prijavljen.
- **When:** doda strošek »Kosilo« v znesku 8,50 €.
- **Then:** strošek se prikaže v njegovem seznamu, uporabniku »bor« pa se ne prikaže.

**AC2 – seznam, iskanje, izvoz in proračuni le z lastnimi podatki**
- **Given:** »ana« ima 3 stroške, »bor« pa 2.
- **When:** »ana« odpre seznam stroškov, išče, izvozi CSV ali odpre pregled proračunov.
- **Then:** vidi samo svoje 3 stroške in svoje proračune. Poraba v pregledu proračunov upošteva le njene stroške.

**AC3 – dostop do tujega stroška (scenarij napake)**
- **Given:** strošek z id 7 pripada uporabniku »bor«.
- **When:** »ana« zahteva `GET`, `PUT` ali `DELETE` na `/api/strosek/7`.
- **Then:** strežnik vrne `404`, strošek pa ostane nespremenjen.

**AC4 – vsak uporabnik ima svoj proračun za kategorijo**
- **Given:** »ana« ima za kategorijo »Hrana« proračun 150,00 €.
- **When:** »bor« za kategorijo »Hrana« nastavi proračun 200,00 €.
- **Then:** »ana« še vedno vidi 150,00 €, »bor« pa 200,00 €.

### Podrobnosti implementacije

- `Strosek` in `Proracun` dobita povezavo na `Uporabnik` (`@ManyToOne`, v JSON-u skrita).
- `Proracun` je edinstven za par (uporabnik, kategorija). Ker se je omejitev spremenila, se proračuni hranijo v novi tabeli `proracun_uporabnika`. Stari proračuni brez lastnika se ne prenesejo.
- Poizvedbe v `StrosekRepository` (`poisci`, `porabaPoKategorijah`) in `ProracunRepository` filtrirajo po id prijavljenega uporabnika.
- `StrosekController` in `ProracunController` prejmeta prijavljenega uporabnika iz zahteve. Pri tujem ali neobstoječem strošku vrneta `404`, da ne razkrijeta, da strošek obstaja.
- Kategorije ostanejo skupne vsem uporabnikom (upravlja jih administrator, US6a in US6b).
- Stroški, vneseni pred to spremembo, nimajo lastnika in se ne prikažejo nikomur.

---

## US6a – Urejanje kategorije

**Zgodba:** Kot administrator želim preimenovati obstoječo kategorijo, da so kategorije stroškov vedno pravilno poimenovane in se pri vseh stroških te kategorije prikaže novo ime.

- **Odgovoren član:** Jure Završnik
- **Prioriteta:** srednja
- **Ocena zahtevnosti:** 3
- **GitHub Issue:** [#20](https://github.com/JureZavrsnik1/stroski-app/issues/20)

### Sprejemni kriteriji

**AC1 – uspešno urejanje kategorije**
- **Given:** administrator je prijavljen in kategorija »Hrana« obstaja.
- **When:** pri kategoriji klikne »Uredi«, spremeni ime v »Prehrana« in klikne »Shrani«.
- **Then:** kategorija se v seznamu prikaže z imenom »Prehrana« in prav tako pri vseh stroških, ki jo uporabljajo.

**AC2 – prazno ime kategorije (scenarij napake)**
- **Given:** administrator je prijavljen in ureja kategorijo.
- **When:** izbriše ime in klikne »Shrani«.
- **Then:** kategorija se ne spremeni in prikaže se sporočilo »Ime kategorije ne sme biti prazno«.

**AC3 – navaden uporabnik ne more urejati (scenarij napake)**
- **Given:** prijavljen je uporabnik z vlogo UPORABNIK.
- **When:** poskuša urediti kategorijo.
- **Then:** gumb »Uredi« se mu ne prikaže, strežnik pa zahtevo za posodobitev zavrne s kodo 403 in kategorija ostane nespremenjena.

### Podrobnosti implementacije

**Poslovna pravila**
- Kategorije lahko ureja samo uporabnik z vlogo `ADMINISTRATOR`.
- Ime kategorije ne sme biti prazno. Presledki na začetku in koncu se odstranijo.
- Ker stroški kažejo na kategorijo, se novo ime samodejno prikaže pri vseh stroških te kategorije.

**Zaledni del**
- `KategorijaController`: `PUT /api/kategorija/{id}` s telesom `{ "naziv": "..." }`. Odgovori: `200` s posodobljeno kategorijo, `400` za prazno ime, `403` za uporabnika, ki ni administrator, `404` za neobstoječo kategorijo. Napake se vrnejo v obliki `{ "napaka": "..." }`.
- Prijavljeni uporabnik se prebere iz zahteve (`PrijavaInterceptor`), vlogo preveri metoda `Uporabnik.jeAdministrator()`.

**Čelni del**
- V `App.jsx` se razdelek »Kategorije« z gumbom »Uredi« prikaže samo, če je v seji vloga `ADMINISTRATOR`.
- Ob kliku na »Uredi« se ime spremeni v vnosno polje z gumboma »Shrani« in »Prekliči«. Sporočilo strežnika o napaki se prikaže pod naslovom razdelka.

**Testiranje**
- Zaledje preizkušeno s klici API (administrator `200`, prazno ime `400`, navaden uporabnik `403`).
- Vmesnik ročno preizkušen za AC1 do AC3 kot `admin1` in `navaden1`.

---

## US6b – Brisanje kategorije

**Zgodba:** Kot administrator želim izbrisati kategorijo, ki je ne potrebujemo več, da seznam kategorij ostane pregleden, hkrati pa ne izgubim stroškov, ki to kategorijo še uporabljajo.

- **Odgovoren član:** Jure Završnik
- **Prioriteta:** srednja
- **Ocena zahtevnosti:** 3
- **GitHub Issue:** [#21](https://github.com/JureZavrsnik1/stroski-app/issues/21)

### Sprejemni kriteriji

**AC1 – uspešno brisanje neuporabljene kategorije**
- **Given:** administrator je prijavljen in kategorija »Darila« obstaja, vendar je noben strošek ne uporablja.
- **When:** pri kategoriji klikne »Izbriši« in potrdi brisanje.
- **Then:** kategorija izgine iz seznama kategorij in iz izbire pri vnosu stroška.

**AC2 – kategorija je v uporabi (scenarij napake)**
- **Given:** administrator je prijavljen in kategorijo »Hrana« uporablja vsaj en strošek.
- **When:** pri kategoriji klikne »Izbriši« in potrdi brisanje.
- **Then:** kategorija se ne izbriše, strežnik vrne kodo 409, prikaže se sporočilo »Kategorije ni mogoče izbrisati, ker jo uporabljajo stroški«, stroški pa ostanejo nespremenjeni.

**AC3 – preklic brisanja**
- **Given:** administrator je prijavljen in je kliknil »Izbriši«.
- **When:** v potrditvenem oknu klikne »Prekliči«.
- **Then:** kategorija ostane v seznamu.

**AC4 – navaden uporabnik ne more brisati (scenarij napake)**
- **Given:** prijavljen je uporabnik z vlogo UPORABNIK.
- **When:** poskuša izbrisati kategorijo.
- **Then:** gumb »Izbriši« se mu ne prikaže, strežnik pa zahtevo zavrne s kodo 403 in kategorija ostane nespremenjena.

### Podrobnosti implementacije

**Poslovna pravila**
- Kategorije lahko briše samo uporabnik z vlogo `ADMINISTRATOR`.
- Kategorije, ki jo uporablja vsaj en strošek, ni mogoče izbrisati. S tem se prepreči izguba povezave med stroški in kategorijo.
- Pred brisanjem se prikaže potrditveno okno, v katerem lahko administrator brisanje prekliče.

**Zaledni del**
- `KategorijaController`: `DELETE /api/kategorija/{id}`. Odgovori: `204` ob uspehu, `403` za uporabnika, ki ni administrator, `404` za neobstoječo kategorijo, `409` z `{ "napaka": "Kategorije ni mogoče izbrisati, ker jo uporabljajo stroški" }`, če kategorijo uporablja strošek.
- `StrosekRepository.existsByKategorijaId(id)` preveri, ali obstaja strošek s to kategorijo.

**Čelni del**
- Gumb »Izbriši« se prikaže samo administratorju. Klik odpre potrditveno okno (`window.confirm`). Ob potrditvi se pokliče `DELETE`, ob napaki pa se prikaže sporočilo strežnika.
- Če je bil filter nastavljen na izbrisano kategorijo, se ponastavi na »Vse kategorije«.

**Testiranje**
- Zaledje preizkušeno s klici API (brisanje neuporabljene kategorije `204`, navaden uporabnik `403`, kategorija v uporabi `409`).
- Vmesnik ročno preizkušen za AC1 do AC4 kot `admin1` in `navaden1`.