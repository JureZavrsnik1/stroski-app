package jar.controller;

import com.jayway.jsonpath.JsonPath;
import jar.model.Kategorija;
import jar.repository.KategorijaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PrijavaInLastniStroskiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private KategorijaRepository kategorijaRepository;

    private Long hranaId;

    @BeforeEach
    void pripravi() {
        Kategorija hrana = new Kategorija();
        hrana.setNaziv("Hrana");
        hranaId = kategorijaRepository.save(hrana).getId();
    }

    private void registriraj(String ime) throws Exception {
        mvc.perform(post("/api/auth/registracija").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoIme\":\"" + ime + "\",\"email\":\"" + ime + "@mail.si\","
                                + "\"geslo\":\"Geslo123\",\"ponovitevGesla\":\"Geslo123\"}"))
                .andExpect(status().isCreated());
    }

    private String prijavi(String ime) throws Exception {
        String odgovor = mvc.perform(post("/api/auth/prijava").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoImeAliEmail\":\"" + ime + "\",\"geslo\":\"Geslo123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(odgovor, "$.zeton");
    }

    private Integer dodajStrosek(String zeton, String naziv, double znesek) throws Exception {
        String odgovor = mvc.perform(post("/api/strosek").header("Authorization", zeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"" + naziv + "\",\"znesek\":" + znesek
                                + ",\"datum\":\"2026-12-01\",\"kategorija\":{\"id\":" + hranaId + "}}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(odgovor, "$.id");
    }

    @Test
    void brezPrijaveJeDostopZavrnjen() throws Exception {
        mvc.perform(get("/api/strosek"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.napaka").value("Prijava je potrebna"));
        mvc.perform(get("/api/strosek").header("Authorization", "Bearer neveljaven"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registracijaVrneUporabnikaBrezGesla() throws Exception {
        mvc.perform(post("/api/auth/registracija").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoIme\":\"ana\",\"email\":\"ana@mail.si\","
                                + "\"geslo\":\"Geslo123\",\"ponovitevGesla\":\"Geslo123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uporabniskoIme").value("ana"))
                .andExpect(jsonPath("$.vloga").value("UPORABNIK"))
                .andExpect(jsonPath("$.gesloHash").doesNotExist());
    }

    @Test
    void neveljavnaInPodvojenaRegistracija() throws Exception {
        mvc.perform(post("/api/auth/registracija").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoIme\":\"ana\",\"email\":\"ana\",\"geslo\":\"kratko\",\"ponovitevGesla\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.napake.email").value("E-poštni naslov ni veljaven"))
                .andExpect(jsonPath("$.napake.geslo").value("Geslo mora imeti vsaj 8 znakov"))
                .andExpect(jsonPath("$.napake.ponovitevGesla").value("Gesli se ne ujemata"));

        registriraj("ana");
        mvc.perform(post("/api/auth/registracija").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoIme\":\"ANA\",\"email\":\"druga@mail.si\","
                                + "\"geslo\":\"Geslo123\",\"ponovitevGesla\":\"Geslo123\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.napaka").value("Uporabniško ime je že zasedeno"));
    }

    @Test
    void prijavaZNapacnimGeslomInZaklep() throws Exception {
        registriraj("ana");
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/prijava").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"uporabniskoImeAliEmail\":\"ana\",\"geslo\":\"napacno\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.napaka").value("Napačno uporabniško ime ali geslo"));
        }
        mvc.perform(post("/api/auth/prijava").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uporabniskoImeAliEmail\":\"ana\",\"geslo\":\"Geslo123\"}"))
                .andExpect(status().isLocked());
    }

    @Test
    void jazInOdjava() throws Exception {
        registriraj("ana");
        String zeton = prijavi("ana@mail.si");

        mvc.perform(get("/api/auth/jaz").header("Authorization", zeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uporabniskoIme").value("ana"));

        mvc.perform(post("/api/auth/odjava").header("Authorization", zeton))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/jaz").header("Authorization", zeton))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void vsakUporabnikVidiInUrejaSamoSvojeStroske() throws Exception {
        registriraj("ana");
        registriraj("bor");
        String ana = prijavi("ana");
        String bor = prijavi("bor");

        dodajStrosek(ana, "Kosilo", 8.5);
        dodajStrosek(ana, "Večerja", 12);
        Integer borovStrosek = dodajStrosek(bor, "Kino", 7);

        mvc.perform(get("/api/strosek").header("Authorization", ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/strosek/iskanje").header("Authorization", bor))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].naziv").value("Kino"));

        mvc.perform(get("/api/strosek/" + borovStrosek).header("Authorization", ana))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/strosek/" + borovStrosek).header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"Vdor\",\"znesek\":1,\"datum\":\"2026-12-01\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/strosek/" + borovStrosek).header("Authorization", ana))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/strosek/" + borovStrosek).header("Authorization", bor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naziv").value("Kino"));
    }

    @Test
    void vsakUporabnikImaSvojProracunInSvojoPorabo() throws Exception {
        registriraj("ana");
        registriraj("bor");
        String ana = prijavi("ana");
        String bor = prijavi("bor");
        dodajStrosek(ana, "Kosilo", 90);
        dodajStrosek(bor, "Pica", 30);

        mvc.perform(put("/api/proracun/" + hranaId).header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"znesek\":150}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/proracun/" + hranaId).header("Authorization", bor)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"znesek\":200}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/proracun/pregled?leto=2026&mesec=12").header("Authorization", ana))
                .andExpect(jsonPath("$[0].proracun").value(150.0))
                .andExpect(jsonPath("$[0].poraba").value(90.0));
        mvc.perform(get("/api/proracun/pregled?leto=2026&mesec=12").header("Authorization", bor))
                .andExpect(jsonPath("$[0].proracun").value(200.0))
                .andExpect(jsonPath("$[0].poraba").value(30.0));
    }
}
