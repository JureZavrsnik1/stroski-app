package jar.controller;

import jar.model.Kategorija;
import jar.model.Uporabnik;
import jar.repository.KategorijaRepository;
import jar.repository.StrosekRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit testi za upravljanje kategorij (US6a urejanje, US6b brisanje).
 * Repozitorija sta nadomeščena z Mockito mocki, zato testi ne potrebujejo baze.
 */
class KategorijaControllerTest {

    private KategorijaRepository kategorijaRepository;
    private StrosekRepository strosekRepository;
    private KategorijaController kontroler;

    private Uporabnik administrator;
    private Uporabnik navadenUporabnik;

    // Pred vsakim testom ustvarimo nov kontroler in dva uporabnika (administrator, navaden)
    @BeforeEach
    void pripravi() {
        kategorijaRepository = mock(KategorijaRepository.class);
        strosekRepository = mock(StrosekRepository.class);
        kontroler = new KategorijaController(kategorijaRepository, strosekRepository);

        administrator = new Uporabnik("admin1", "admin1@mail.si", "hash");
        administrator.setVloga(Uporabnik.VLOGA_ADMINISTRATOR);

        navadenUporabnik = new Uporabnik("navaden1", "navaden1@mail.si", "hash");
    }

    // Pomožna metoda: ustvari kategorijo z danim imenom
    private Kategorija kategorija(String naziv) {
        Kategorija k = new Kategorija();
        k.setNaziv(naziv);
        return k;
    }

    // ---------- UREJANJE (US6a) ----------

    @Test
    @DisplayName("Administrator uspešno preimenuje kategorijo (200)")
    void administratorPreimenujeKategorijo() {
        when(kategorijaRepository.findById(1L)).thenReturn(Optional.of(kategorija("Hrana")));
        // save vrne kategorijo, ki jo je prejel
        when(kategorijaRepository.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        // presledki okoli imena se morajo odstraniti
        ResponseEntity<Object> odgovor = kontroler.posodobi(1L, kategorija("  Prehrana  "), administrator);

        assertEquals(200, odgovor.getStatusCode().value());
        Kategorija shranjena = (Kategorija) odgovor.getBody();
        assertEquals("Prehrana", shranjena.getNaziv());
    }

    @Test
    @DisplayName("Prazno ime kategorije vrne 400 in ničesar ne shrani")
    void praznoImeVrne400() {
        when(kategorijaRepository.findById(1L)).thenReturn(Optional.of(kategorija("Hrana")));

        ResponseEntity<Object> odgovor = kontroler.posodobi(1L, kategorija("   "), administrator);

        assertEquals(400, odgovor.getStatusCode().value());
        Map<?, ?> telo = (Map<?, ?>) odgovor.getBody();
        assertEquals("Ime kategorije ne sme biti prazno", telo.get("napaka"));
        verify(kategorijaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Navaden uporabnik ne more urejati kategorije (403)")
    void navadenUporabnikNeMoreUrejati() {
        ResponseEntity<Object> odgovor = kontroler.posodobi(1L, kategorija("Prehrana"), navadenUporabnik);

        assertEquals(403, odgovor.getStatusCode().value());
        verify(kategorijaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Urejanje neobstoječe kategorije vrne 404")
    void urejanjeNeobstojeceKategorijeVrne404() {
        when(kategorijaRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<Object> odgovor = kontroler.posodobi(99L, kategorija("Prehrana"), administrator);

        assertEquals(404, odgovor.getStatusCode().value());
        verify(kategorijaRepository, never()).save(any());
    }

    // ---------- BRISANJE (US6b) ----------

    @Test
    @DisplayName("Administrator izbriše neuporabljeno kategorijo (204)")
    void administratorIzbriseNeuporabljenoKategorijo() {
        when(kategorijaRepository.existsById(5L)).thenReturn(true);
        when(strosekRepository.existsByKategorijaId(5L)).thenReturn(false);

        ResponseEntity<Object> odgovor = kontroler.izbrisi(5L, administrator);

        assertEquals(204, odgovor.getStatusCode().value());
        verify(kategorijaRepository).deleteById(5L);
    }

    @Test
    @DisplayName("Kategorije, ki jo uporablja strošek, ni mogoče izbrisati (409)")
    void uporabljenaKategorijaSeNeIzbrise() {
        when(kategorijaRepository.existsById(2L)).thenReturn(true);
        when(strosekRepository.existsByKategorijaId(2L)).thenReturn(true);

        ResponseEntity<Object> odgovor = kontroler.izbrisi(2L, administrator);

        assertEquals(409, odgovor.getStatusCode().value());
        Map<?, ?> telo = (Map<?, ?>) odgovor.getBody();
        assertEquals("Kategorije ni mogoče izbrisati, ker jo uporabljajo stroški", telo.get("napaka"));
        verify(kategorijaRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Navaden uporabnik ne more brisati kategorije (403)")
    void navadenUporabnikNeMoreBrisati() {
        ResponseEntity<Object> odgovor = kontroler.izbrisi(5L, navadenUporabnik);

        assertEquals(403, odgovor.getStatusCode().value());
        verify(kategorijaRepository, never()).deleteById(any());
    }
}