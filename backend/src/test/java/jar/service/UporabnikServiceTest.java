package jar.service;

import jar.dto.PrijavaOdgovor;
import jar.dto.PrijavaZahteva;
import jar.dto.RegistracijaZahteva;
import jar.model.Seja;
import jar.model.Uporabnik;
import jar.repository.SejaRepository;
import jar.repository.UporabnikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Enotni testi za poslovno logiko registracije, prijave in odjave (US3, US4).
 * Odgovoren: Samuel Perovšek
 *
 * Testira se samo razred UporabnikService. Repozitorija sta nadomeščena z Mockito
 * objekti (@Mock), ura pa je fiksna (Clock.fixed), zato testi ne potrebujejo baze,
 * so ponovljivi in neodvisni od trenutnega časa.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UporabnikService – registracija, prijava in seje")
class UporabnikServiceTest {

    // Fiksen trenutek "zdaj", na katerega se nanašajo vsi časovni izračuni v testih.
    private static final Instant ZDAJ = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDateTime ZDAJ_LOKALNO = LocalDateTime.ofInstant(ZDAJ, ZoneOffset.UTC);

    @Mock
    private UporabnikRepository uporabnikRepository;

    @Mock
    private SejaRepository sejaRepository;

    // BCrypt z najnižjo močjo (4), da so testi hitri. Algoritem je enak kot v aplikaciji.
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private UporabnikService servis;

    @BeforeEach
    void pripravi() {
        servis = servisObCasu(ZDAJ);
        // save() vrne isti objekt, kot ga dobi (tako se obnaša tudi JPA). lenient(), ker ga ne kliče vsak test.
        lenient().when(uporabnikRepository.save(any(Uporabnik.class))).thenAnswer(klic -> klic.getArgument(0));
        lenient().when(sejaRepository.save(any(Seja.class))).thenAnswer(klic -> klic.getArgument(0));
    }

    // Ustvari servis, ki "misli", da je trenutni čas enak podanemu trenutku.
    private UporabnikService servisObCasu(Instant trenutek) {
        return new UporabnikService(uporabnikRepository, sejaRepository, passwordEncoder,
                Clock.fixed(trenutek, ZoneOffset.UTC));
    }

    // Pripravi obstoječega uporabnika "ana" z geslom "Geslo123", ki ga repozitorij najde po imenu in e-pošti.
    private Uporabnik obstojecaAna() {
        Uporabnik ana = new Uporabnik("ana", "ana@mail.si", passwordEncoder.encode("Geslo123"));
        lenient().when(uporabnikRepository.findByUporabniskoImeIgnoreCase("ana")).thenReturn(Optional.of(ana));
        lenient().when(uporabnikRepository.findByEmailIgnoreCase("ana@mail.si")).thenReturn(Optional.of(ana));
        return ana;
    }

    @Nested
    @DisplayName("Registracija (US3)")
    class Registracija {

        @Test
        @DisplayName("Veljavni podatki: račun se shrani z vlogo UPORABNIK in zgoščenim geslom")
        void veljavniPodatkiShranijoRacun() {
            Uporabnik uporabnik = servis.registriraj(
                    new RegistracijaZahteva("ana", "Ana@Mail.si", "Geslo123", "Geslo123"));

            assertAll(
                    () -> assertEquals("ana", uporabnik.getUporabniskoIme()),
                    // e-pošta se shrani z malimi črkami
                    () -> assertEquals("ana@mail.si", uporabnik.getEmail()),
                    // z registracijo ni mogoče dobiti vloge administratorja
                    () -> assertEquals(Uporabnik.VLOGA_UPORABNIK, uporabnik.getVloga()),
                    // geslo ni shranjeno v čistem besedilu, ampak kot BCrypt zgostitev
                    () -> assertNotEquals("Geslo123", uporabnik.getGesloHash()),
                    () -> assertTrue(passwordEncoder.matches("Geslo123", uporabnik.getGesloHash())));
            verify(uporabnikRepository).save(uporabnik);
        }

        @Test
        @DisplayName("Presledki na začetku in koncu imena ter e-pošte se odstranijo")
        void presledkiSeOdstranijo() {
            Uporabnik uporabnik = servis.registriraj(
                    new RegistracijaZahteva("  ana  ", " ana@mail.si ", "Geslo123", "Geslo123"));

            assertEquals("ana", uporabnik.getUporabniskoIme());
            assertEquals("ana@mail.si", uporabnik.getEmail());
        }

        // Vsaka vrstica je en neveljaven vnos: zahteva, polje z napako in pričakovano sporočilo.
        static Stream<Arguments> neveljavneZahteve() {
            return Stream.of(
                    Arguments.of(new RegistracijaZahteva("", "ana@mail.si", "Geslo123", "Geslo123"),
                            "uporabniskoIme", "Uporabniško ime je obvezno"),
                    Arguments.of(new RegistracijaZahteva("an", "ana@mail.si", "Geslo123", "Geslo123"),
                            "uporabniskoIme", "Uporabniško ime mora imeti 3–30 znakov (črke, številke, . _ -)"),
                    Arguments.of(new RegistracijaZahteva("anže", "anze@mail.si", "Geslo123", "Geslo123"),
                            "uporabniskoIme", "Uporabniško ime mora imeti 3–30 znakov (črke, številke, . _ -)"),
                    Arguments.of(new RegistracijaZahteva("ana", "", "Geslo123", "Geslo123"),
                            "email", "E-poštni naslov je obvezen"),
                    Arguments.of(new RegistracijaZahteva("ana", "anamail.si", "Geslo123", "Geslo123"),
                            "email", "E-poštni naslov ni veljaven"),
                    Arguments.of(new RegistracijaZahteva("ana", "ana@mail.si", "kratko", "kratko"),
                            "geslo", "Geslo mora imeti vsaj 8 znakov"),
                    Arguments.of(new RegistracijaZahteva("ana", "ana@mail.si", "        ", "        "),
                            "geslo", "Geslo je obvezno"),
                    Arguments.of(new RegistracijaZahteva("ana", "ana@mail.si", "Geslo123", "Geslo124"),
                            "ponovitevGesla", "Gesli se ne ujemata"),
                    Arguments.of(new RegistracijaZahteva("ana", "ana@mail.si", "Geslo123", null),
                            "ponovitevGesla", "Ponovitev gesla je obvezna"));
        }

        @ParameterizedTest(name = "[{index}] polje {1}: {2}")
        @MethodSource("neveljavneZahteve")
        @DisplayName("Neveljavni podatki: račun se ne ustvari, vrne se sporočilo za napačno polje")
        void neveljavniPodatkiSoZavrnjeni(RegistracijaZahteva zahteva, String polje, String sporocilo) {
            NeveljavniPodatkiException napaka =
                    assertThrows(NeveljavniPodatkiException.class, () -> servis.registriraj(zahteva));

            assertEquals(sporocilo, napaka.getNapake().get(polje));
            // ob napaki se v bazo ne sme nič zapisati
            verify(uporabnikRepository, never()).save(any());
        }

        @Test
        @DisplayName("Več napačnih polj: vse napake se vrnejo naenkrat")
        void vseNapakeNaenkrat() {
            NeveljavniPodatkiException napaka = assertThrows(NeveljavniPodatkiException.class,
                    () -> servis.registriraj(new RegistracijaZahteva(null, null, null, null)));

            assertEquals(4, napaka.getNapake().size());
        }

        @Test
        @DisplayName("Zasedeno uporabniško ime (ne glede na velike črke) vrne napako")
        void zasedenoUporabniskoIme() {
            when(uporabnikRepository.existsByUporabniskoImeIgnoreCase("ANA")).thenReturn(true);

            ZasedenoException napaka = assertThrows(ZasedenoException.class,
                    () -> servis.registriraj(new RegistracijaZahteva("ANA", "nova@mail.si", "Geslo123", "Geslo123")));

            assertEquals("Uporabniško ime je že zasedeno", napaka.getMessage());
            verify(uporabnikRepository, never()).save(any());
        }

        @Test
        @DisplayName("Zasedena e-pošta vrne napako")
        void zasedenEmail() {
            when(uporabnikRepository.existsByEmailIgnoreCase("ana@mail.si")).thenReturn(true);

            ZasedenoException napaka = assertThrows(ZasedenoException.class,
                    () -> servis.registriraj(new RegistracijaZahteva("bor", "ana@mail.si", "Geslo123", "Geslo123")));

            assertEquals("E-poštni naslov je že v uporabi", napaka.getMessage());
            verify(uporabnikRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Prijava (US4)")
    class Prijava {

        @Test
        @DisplayName("Pravilno ime in geslo: vrne se žeton, nastane seja, ki velja 8 ur")
        void uspesnaPrijavaZImenom() {
            obstojecaAna();

            PrijavaOdgovor odgovor = servis.prijavi(new PrijavaZahteva("ana", "Geslo123"));

            // ujamemo sejo, ki jo servis shrani, in preverimo njene podatke
            ArgumentCaptor<Seja> seja = ArgumentCaptor.forClass(Seja.class);
            verify(sejaRepository).save(seja.capture());
            assertAll(
                    () -> assertEquals("ana", odgovor.uporabniskoIme()),
                    () -> assertEquals(Uporabnik.VLOGA_UPORABNIK, odgovor.vloga()),
                    () -> assertEquals(odgovor.zeton(), seja.getValue().getZeton()),
                    // 32 naključnih bajtov v Base64 brez polnila = 43 znakov
                    () -> assertEquals(43, odgovor.zeton().length()),
                    () -> assertEquals(ZDAJ_LOKALNO.plusHours(8), seja.getValue().getPoteceOb()));
        }

        @Test
        @DisplayName("Prijava z e-pošto poišče uporabnika po e-pošti")
        void uspesnaPrijavaZEmailom() {
            obstojecaAna();

            PrijavaOdgovor odgovor = servis.prijavi(new PrijavaZahteva("ana@mail.si", "Geslo123"));

            assertEquals("ana", odgovor.uporabniskoIme());
            verify(uporabnikRepository, never()).findByUporabniskoImeIgnoreCase(anyString());
        }

        @Test
        @DisplayName("Napačno geslo: prijava ne uspe in števec neuspešnih prijav se poveča")
        void napacnoGeslo() {
            Uporabnik ana = obstojecaAna();

            NeuspesnaPrijavaException napaka = assertThrows(NeuspesnaPrijavaException.class,
                    () -> servis.prijavi(new PrijavaZahteva("ana", "napacno")));

            assertEquals(UporabnikService.NAPACNI_PODATKI, napaka.getMessage());
            assertEquals(1, ana.getNeuspesnePrijave());
            verify(sejaRepository, never()).save(any());
        }

        @Test
        @DisplayName("Neobstoječ uporabnik dobi enako sporočilo kot pri napačnem geslu")
        void neobstojecUporabnik() {
            when(uporabnikRepository.findByUporabniskoImeIgnoreCase("nihce")).thenReturn(Optional.empty());

            NeuspesnaPrijavaException napaka = assertThrows(NeuspesnaPrijavaException.class,
                    () -> servis.prijavi(new PrijavaZahteva("nihce", "Geslo123")));

            // sporočilo ne sme razkriti, ali uporabnik obstaja
            assertEquals(UporabnikService.NAPACNI_PODATKI, napaka.getMessage());
        }

        // Prazen niz je zapisan kot '', manjkajoča vrednost (brez narekovajev) pa pomeni null.
        @ParameterizedTest(name = "[{index}] ime=\"{0}\", geslo=\"{1}\"")
        @CsvSource({"'', Geslo123", "ana, ''", "'   ', Geslo123", "ana,", "ana, '   '"})
        @DisplayName("Prazno ime ali geslo: zahteva se zavrne, brez iskanja v bazi")
        void praznaPolja(String ime, String geslo) {
            NeveljavniPodatkiException napaka = assertThrows(NeveljavniPodatkiException.class,
                    () -> servis.prijavi(new PrijavaZahteva(ime, geslo)));

            assertEquals("Vnesite uporabniško ime in geslo", napaka.getNapake().get("prijava"));
            verifyNoInteractions(uporabnikRepository);
        }
    }

    @Nested
    @DisplayName("Zaklep računa po neuspešnih prijavah (US4, AC4)")
    class Zaklep {

        @Test
        @DisplayName("Po 5 napačnih geslih je račun zaklenjen 15 minut, tudi za pravilno geslo")
        void zaklepPoPetihNeuspesnihPrijavah() {
            Uporabnik ana = obstojecaAna();
            for (int i = 0; i < UporabnikService.NAJVEC_NEUSPESNIH_PRIJAV; i++) {
                assertThrows(NeuspesnaPrijavaException.class,
                        () -> servis.prijavi(new PrijavaZahteva("ana", "napacno")));
            }

            ZaklenjenRacunException napaka = assertThrows(ZaklenjenRacunException.class,
                    () -> servis.prijavi(new PrijavaZahteva("ana", "Geslo123")));

            assertEquals(UporabnikService.ZAKLENJEN_RACUN, napaka.getMessage());
            assertEquals(ZDAJ_LOKALNO.plusMinutes(15), ana.getZaklenjenDo());
        }

        @Test
        @DisplayName("Uspešna prijava ponastavi števec, zato se štejejo le zaporedne napake")
        void uspesnaPrijavaPonastaviStevec() {
            Uporabnik ana = obstojecaAna();
            ana.setNeuspesnePrijave(4);

            servis.prijavi(new PrijavaZahteva("ana", "Geslo123"));

            assertEquals(0, ana.getNeuspesnePrijave());
            assertNull(ana.getZaklenjenDo());
        }

        @Test
        @DisplayName("Po preteku 15 minut se uporabnik spet lahko prijavi")
        void zaklepPotece() {
            Uporabnik ana = obstojecaAna();
            ana.setZaklenjenDo(ZDAJ_LOKALNO.plusMinutes(15));

            // en trenutek pred koncem zaklepa je račun še zaklenjen
            assertThrows(ZaklenjenRacunException.class,
                    () -> servisObCasu(ZDAJ.plusSeconds(15 * 60 - 1)).prijavi(new PrijavaZahteva("ana", "Geslo123")));

            PrijavaOdgovor odgovor = servisObCasu(ZDAJ.plusSeconds(15 * 60))
                    .prijavi(new PrijavaZahteva("ana", "Geslo123"));

            assertEquals("ana", odgovor.uporabniskoIme());
        }
    }

    @Nested
    @DisplayName("Seja in odjava (US4, AC5)")
    class SejaInOdjava {

        @Test
        @DisplayName("Veljaven žeton vrne prijavljenega uporabnika")
        void veljavenZeton() {
            Uporabnik ana = obstojecaAna();
            when(sejaRepository.findById("zeton"))
                    .thenReturn(Optional.of(new Seja("zeton", ana, ZDAJ_LOKALNO, ZDAJ_LOKALNO.plusHours(8))));

            assertEquals(Optional.of(ana), servis.poisciPoZetonu("zeton"));
        }

        @Test
        @DisplayName("Potekel žeton ni veljaven, seja se izbriše")
        void potekelZeton() {
            Uporabnik ana = obstojecaAna();
            // seja je potekla natanko zdaj (meja je izključena)
            Seja seja = new Seja("zeton", ana, ZDAJ_LOKALNO.minusHours(8), ZDAJ_LOKALNO);
            when(sejaRepository.findById("zeton")).thenReturn(Optional.of(seja));

            assertTrue(servis.poisciPoZetonu("zeton").isEmpty());
            verify(sejaRepository).delete(seja);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Manjkajoč žeton: uporabnik ni prijavljen, baza se ne kliče")
        void manjkajocZeton(String zeton) {
            assertTrue(servis.poisciPoZetonu(zeton).isEmpty());
            verifyNoInteractions(sejaRepository);
        }

        @Test
        @DisplayName("Odjava izbriše sejo, zato žeton ni več veljaven")
        void odjavaIzbriseSejo() {
            Seja seja = new Seja("zeton", obstojecaAna(), ZDAJ_LOKALNO, ZDAJ_LOKALNO.plusHours(8));
            when(sejaRepository.findById("zeton")).thenReturn(Optional.of(seja));

            servis.odjavi("zeton");

            verify(sejaRepository).delete(seja);
        }
    }
}
