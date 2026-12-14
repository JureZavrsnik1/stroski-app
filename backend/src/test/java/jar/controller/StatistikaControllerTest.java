package jar.controller;

import com.jayway.jsonpath.JsonPath;
import jar.model.Kategorija;
import jar.repository.KategorijaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("StatistikaController – endpointi statistike porabe (US7)")
class StatistikaControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private KategorijaRepository kategorijaRepository;

    private Long hranaId;
    private String ana;
    private String bor;

    @BeforeEach
    void pripravi() throws Exception {
        Kategorija hrana = new Kategorija();
        hrana.setNaziv("Hrana");
        hranaId = kategorijaRepository.save(hrana).getId();
        ana = registrirajInPrijavi("ana");
        bor = registrirajInPrijavi("bor");
    }

    private String registrirajInPrijavi(String ime) throws Exception {
        mvc.perform(post("/api/auth/registracija").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoIme\":\"" + ime + "\",\"email\":\"" + ime + "@mail.si\","
                                + "\"geslo\":\"Geslo123\",\"ponovitevGesla\":\"Geslo123\"}"))
                .andExpect(status().isCreated());
        String odgovor = mvc.perform(post("/api/auth/prijava").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoImeAliEmail\":\"" + ime + "\",\"geslo\":\"Geslo123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(odgovor, "$.zeton");
    }

    private void dodajStrosek(String zeton, double znesek, String datum) throws Exception {
        mvc.perform(post("/api/strosek").header("Authorization", zeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"Strošek\",\"znesek\":" + znesek + ",\"datum\":\"" + datum
                                + "\",\"kategorija\":{\"id\":" + hranaId + "}}"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Povzetek: vrne skupno porabo, število in povprečje; meji obdobja sta vključeni")
    void povzetekDecembra() throws Exception {
        dodajStrosek(ana, 10.00, "2026-12-01");
        dodajStrosek(ana, 20.50, "2026-12-15");
        dodajStrosek(ana, 31.50, "2026-12-31");
        dodajStrosek(ana, 99.00, "2026-11-30");

        mvc.perform(get("/api/statistika/povzetek?od=2026-12-01&do=2026-12-31").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.od").value("2026-12-01"))
                .andExpect(jsonPath("$.do").value("2026-12-31"))
                .andExpect(jsonPath("$.skupaj").value(62.0))
                .andExpect(jsonPath("$.steviloStroskov").value(3))
                .andExpect(jsonPath("$.povprecjeNaDan").value(2.0));
    }

    @Test
    @DisplayName("Povzetek: upošteva samo stroške prijavljenega uporabnika (AC7)")
    void samoLastniStroski() throws Exception {
        dodajStrosek(ana, 40.00, "2026-12-10");
        dodajStrosek(bor, 500.00, "2026-12-10");

        mvc.perform(get("/api/statistika/povzetek?od=2026-12-01&do=2026-12-31").header("Authorization", ana))
                .andExpect(jsonPath("$.skupaj").value(40.0))
                .andExpect(jsonPath("$.steviloStroskov").value(1));
    }

    @Test
    @DisplayName("Povzetek: obdobje brez stroškov vrne ničle (AC5)")
    void praznoObdobje() throws Exception {
        mvc.perform(get("/api/statistika/povzetek?od=2026-12-01&do=2026-12-31").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skupaj").value(0.0))
                .andExpect(jsonPath("$.steviloStroskov").value(0))
                .andExpect(jsonPath("$.povprecjeNaDan").value(0.0));
    }

    @Test
    @DisplayName("Povzetek: začetni datum po končnem vrne 400 (AC6)")
    void zacetekPoKoncu() throws Exception {
        mvc.perform(get("/api/statistika/povzetek?od=2026-12-31&do=2026-12-01").header("Authorization", ana))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.napaka").value("Začetni datum ne sme biti po končnem"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = {"?od=2026-12-01", "?do=2026-12-31", ""})
    @DisplayName("Povzetek: manjkajoč datum vrne 400")
    void manjkajocDatum(String parametri) throws Exception {
        mvc.perform(get("/api/statistika/povzetek" + parametri).header("Authorization", ana))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.napaka").value("Začetni in končni datum sta obvezna"));
    }

    @Test
    @DisplayName("Povzetek: napačna oblika datuma vrne 400")
    void napacnaOblikaDatuma() throws Exception {
        mvc.perform(get("/api/statistika/povzetek?od=1.12.2026&do=2026-12-31").header("Authorization", ana))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.napaka").value("Datum mora biti v obliki LLLL-MM-DD"));
    }

    @Test
    @DisplayName("Povzetek: brez prijave vrne 401")
    void brezPrijave() throws Exception {
        mvc.perform(get("/api/statistika/povzetek?od=2026-12-01&do=2026-12-31"))
                .andExpect(status().isUnauthorized());
    }
}
