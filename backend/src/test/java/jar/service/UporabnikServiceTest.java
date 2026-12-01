package jar.service;

import jar.dto.PrijavaOdgovor;
import jar.dto.PrijavaZahteva;
import jar.dto.RegistracijaZahteva;
import jar.model.Seja;
import jar.model.Uporabnik;
import jar.repository.SejaRepository;
import jar.repository.UporabnikRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UporabnikServiceTest {

    private static final Instant ZACETEK = Instant.parse("2026-12-01T10:00:00Z");

    private UporabnikRepository uporabnikRepository;
    private SejaRepository sejaRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private Clock clock;

    @BeforeEach
    void pripravi() {
        uporabnikRepository = mock(UporabnikRepository.class);
        sejaRepository = mock(SejaRepository.class);
        clock = Clock.fixed(ZACETEK, ZoneOffset.UTC);
        when(uporabnikRepository.save(any(Uporabnik.class))).thenAnswer(klic -> klic.getArgument(0));
        when(sejaRepository.save(any(Seja.class))).thenAnswer(klic -> klic.getArgument(0));
    }

    private UporabnikService servis() {
        return new UporabnikService(uporabnikRepository, sejaRepository, passwordEncoder, clock);
    }

    private Uporabnik ana() {
        Uporabnik ana = new Uporabnik("ana", "ana@mail.si", passwordEncoder.encode("Geslo123"));
        when(uporabnikRepository.findByUporabniskoImeIgnoreCase("ana")).thenReturn(Optional.of(ana));
        when(uporabnikRepository.findByEmailIgnoreCase("ana@mail.si")).thenReturn(Optional.of(ana));
        return ana;
    }

    @Test
    void registracijaShraniUporabnikaZZgoscenimGeslom() {
        Uporabnik uporabnik = servis().registriraj(
                new RegistracijaZahteva("ana", "Ana@Mail.si", "Geslo123", "Geslo123"));

        assertEquals("ana", uporabnik.getUporabniskoIme());
        assertEquals("ana@mail.si", uporabnik.getEmail());
        assertEquals(Uporabnik.VLOGA_UPORABNIK, uporabnik.getVloga());
        assertNotEquals("Geslo123", uporabnik.getGesloHash());
        assertTrue(passwordEncoder.matches("Geslo123", uporabnik.getGesloHash()));
    }

    @Test
    void registracijaZavrnePrekratkoGeslo() {
        NeveljavniPodatkiException napaka = assertThrows(NeveljavniPodatkiException.class,
                () -> servis().registriraj(new RegistracijaZahteva("ana", "ana@mail.si", "kratko", "kratko")));

        assertEquals("Geslo mora imeti vsaj 8 znakov", napaka.getNapake().get("geslo"));
        verify(uporabnikRepository, never()).save(any());
    }

    @Test
    void registracijaZavrneGesliKiSeNeUjemata() {
        NeveljavniPodatkiException napaka = assertThrows(NeveljavniPodatkiException.class,
                () -> servis().registriraj(new RegistracijaZahteva("ana", "ana@mail.si", "Geslo123", "Geslo124")));

        assertEquals("Gesli se ne ujemata", napaka.getNapake().get("ponovitevGesla"));
    }

    @Test
    void registracijaZavrneNeveljavenEmailInPraznaPolja() {
        NeveljavniPodatkiException napaka = assertThrows(NeveljavniPodatkiException.class,
                () -> servis().registriraj(new RegistracijaZahteva("", "anamail.si", "", "")));

        assertEquals("Uporabniško ime je obvezno", napaka.getNapake().get("uporabniskoIme"));
        assertEquals("E-poštni naslov ni veljaven", napaka.getNapake().get("email"));
        assertEquals("Geslo je obvezno", napaka.getNapake().get("geslo"));
    }

    @Test
    void registracijaZavrneZasedenoUporabniskoIme() {
        when(uporabnikRepository.existsByUporabniskoImeIgnoreCase("ANA")).thenReturn(true);

        ZasedenoException napaka = assertThrows(ZasedenoException.class,
                () -> servis().registriraj(new RegistracijaZahteva("ANA", "nova@mail.si", "Geslo123", "Geslo123")));

        assertEquals("Uporabniško ime je že zasedeno", napaka.getMessage());
    }

    @Test
    void registracijaZavrneZasedenEmail() {
        when(uporabnikRepository.existsByEmailIgnoreCase("ana@mail.si")).thenReturn(true);

        ZasedenoException napaka = assertThrows(ZasedenoException.class,
                () -> servis().registriraj(new RegistracijaZahteva("bor", "ana@mail.si", "Geslo123", "Geslo123")));

        assertEquals("E-poštni naslov je že v uporabi", napaka.getMessage());
    }

    @Test
    void prijavaZUporabniskimImenomVrneZeton() {
        Uporabnik ana = ana();
        ana.setNeuspesnePrijave(3);

        PrijavaOdgovor odgovor = servis().prijavi(new PrijavaZahteva("ana", "Geslo123"));

        assertFalse(odgovor.zeton().isBlank());
        assertEquals("ana", odgovor.uporabniskoIme());
        assertEquals(0, ana.getNeuspesnePrijave());
        verify(sejaRepository).save(any(Seja.class));
    }

    @Test
    void prijavaZEmailomUspe() {
        ana();

        PrijavaOdgovor odgovor = servis().prijavi(new PrijavaZahteva("ana@mail.si", "Geslo123"));

        assertEquals("ana", odgovor.uporabniskoIme());
    }

    @Test
    void napacnoGesloPovecaStevecNeuspesnihPrijav() {
        Uporabnik ana = ana();

        NeuspesnaPrijavaException napaka = assertThrows(NeuspesnaPrijavaException.class,
                () -> servis().prijavi(new PrijavaZahteva("ana", "napacno")));

        assertEquals(UporabnikService.NAPACNI_PODATKI, napaka.getMessage());
        assertEquals(1, ana.getNeuspesnePrijave());
    }

    @Test
    void neobstojecUporabnikDobiEnakoSporocilo() {
        when(uporabnikRepository.findByUporabniskoImeIgnoreCase("nihce")).thenReturn(Optional.empty());

        NeuspesnaPrijavaException napaka = assertThrows(NeuspesnaPrijavaException.class,
                () -> servis().prijavi(new PrijavaZahteva("nihce", "Geslo123")));

        assertEquals(UporabnikService.NAPACNI_PODATKI, napaka.getMessage());
    }

    @Test
    void praznaPoljaPriPrijaviNisoDovoljena() {
        assertThrows(NeveljavniPodatkiException.class, () -> servis().prijavi(new PrijavaZahteva("ana", "")));
    }

    @Test
    void popetihNeuspesnihPrijavahJeRacunZaklenjen() {
        ana();
        UporabnikService servis = servis();
        for (int i = 0; i < UporabnikService.NAJVEC_NEUSPESNIH_PRIJAV; i++) {
            assertThrows(NeuspesnaPrijavaException.class, () -> servis.prijavi(new PrijavaZahteva("ana", "napacno")));
        }

        ZaklenjenRacunException napaka = assertThrows(ZaklenjenRacunException.class,
                () -> servis.prijavi(new PrijavaZahteva("ana", "Geslo123")));

        assertEquals(UporabnikService.ZAKLENJEN_RACUN, napaka.getMessage());
    }

    @Test
    void poPetnajstihMinutahZaklepPotece() {
        Uporabnik ana = ana();
        ana.setZaklenjenDo(LocalDateTime.ofInstant(ZACETEK, ZoneOffset.UTC).plusMinutes(15));
        clock = Clock.fixed(ZACETEK.plusSeconds(15 * 60), ZoneId.of("UTC"));

        PrijavaOdgovor odgovor = servis().prijavi(new PrijavaZahteva("ana", "Geslo123"));

        assertEquals("ana", odgovor.uporabniskoIme());
    }

    @Test
    void potekelZetonNiVeljavenInSeIzbrise() {
        Uporabnik ana = ana();
        LocalDateTime zdaj = LocalDateTime.ofInstant(ZACETEK, ZoneOffset.UTC);
        Seja seja = new Seja("zeton", ana, zdaj.minusHours(9), zdaj.minusHours(1));
        when(sejaRepository.findById("zeton")).thenReturn(Optional.of(seja));

        assertTrue(servis().poisciPoZetonu("zeton").isEmpty());
        verify(sejaRepository).delete(seja);
    }

    @Test
    void veljavenZetonVrneUporabnika() {
        Uporabnik ana = ana();
        LocalDateTime zdaj = LocalDateTime.ofInstant(ZACETEK, ZoneOffset.UTC);
        when(sejaRepository.findById("zeton")).thenReturn(Optional.of(new Seja("zeton", ana, zdaj, zdaj.plusHours(8))));

        assertEquals(Optional.of(ana), servis().poisciPoZetonu("zeton"));
    }
}
