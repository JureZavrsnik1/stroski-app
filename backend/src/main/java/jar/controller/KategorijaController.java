package jar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jar.config.PrijavaInterceptor;
import jar.model.Kategorija;
import jar.model.Uporabnik;
import jar.repository.KategorijaRepository;
import jar.repository.StrosekRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/kategorija")
@Tag(name = "Kategorije", description = "Upravljanje kategorij stroškov (CRUD operacije)")
public class KategorijaController {

    private final KategorijaRepository kategorijaRepository;
    private final StrosekRepository strosekRepository;

    public KategorijaController(KategorijaRepository kategorijaRepository,
                                StrosekRepository strosekRepository) {
        this.kategorijaRepository = kategorijaRepository;
        this.strosekRepository = strosekRepository;
    }

    // Pomožna metoda: odgovor z napako v obliki {"napaka": "sporočilo"}
    private ResponseEntity<Object> napaka(HttpStatus status, String sporocilo) {
        return ResponseEntity.status(status).body(Map.of("napaka", sporocilo));
    }

    // CREATE
    @Operation(summary = "Ustvari novo kategorijo")
    @PostMapping
    public Kategorija ustvari(@RequestBody Kategorija kategorija) {
        return kategorijaRepository.save(kategorija);
    }

    // READ vse
    @Operation(summary = "Vrne vse kategorije")
    @GetMapping
    public List<Kategorija> pridobiVse() {
        return kategorijaRepository.findAll();
    }

    // READ ena
    @Operation(summary = "Vrne eno kategorijo po ID-ju")
    @ApiResponse(responseCode = "404", description = "Kategorija ne obstaja")
    @GetMapping("/{id}")
    public ResponseEntity<Kategorija> pridobiEno(@PathVariable Long id) {
        Optional<Kategorija> rezultat = kategorijaRepository.findById(id);
        if (rezultat.isPresent()) {
            return ResponseEntity.ok(rezultat.get());
        }
        return ResponseEntity.notFound().build();
    }

    // UPDATE (samo administrator)
    @Operation(summary = "Posodobi kategorijo (samo administrator)")
    @ApiResponse(responseCode = "400", description = "Ime kategorije je prazno")
    @ApiResponse(responseCode = "403", description = "Uporabnik ni administrator")
    @ApiResponse(responseCode = "404", description = "Kategorija ne obstaja")
    @PutMapping("/{id}")
    public ResponseEntity<Object> posodobi(
            @PathVariable Long id,
            @RequestBody Kategorija nova,
            @Parameter(hidden = true) @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {

        // 1. Samo administrator sme urejati kategorije
        if (!uporabnik.jeAdministrator()) {
            return napaka(HttpStatus.FORBIDDEN, "Kategorije lahko ureja samo administrator");
        }

        // 2. Kategorija mora obstajati
        Optional<Kategorija> rezultat = kategorijaRepository.findById(id);
        if (rezultat.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // 3. Ime ne sme biti prazno
        if (nova.getNaziv() == null || nova.getNaziv().isBlank()) {
            return napaka(HttpStatus.BAD_REQUEST, "Ime kategorije ne sme biti prazno");
        }

        Kategorija obstojeca = rezultat.get();
        obstojeca.setNaziv(nova.getNaziv().trim());
        return ResponseEntity.ok(kategorijaRepository.save(obstojeca));
    }

    // DELETE (samo administrator)
    @Operation(summary = "Izbriše kategorijo (samo administrator)",
               description = "Kategorije, ki jo uporablja kakšen strošek, ni mogoče izbrisati.")
    @ApiResponse(responseCode = "204", description = "Kategorija je izbrisana")
    @ApiResponse(responseCode = "403", description = "Uporabnik ni administrator")
    @ApiResponse(responseCode = "404", description = "Kategorija ne obstaja")
    @ApiResponse(responseCode = "409", description = "Kategorijo uporabljajo stroški")
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> izbrisi(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {

        // 1. Samo administrator sme brisati kategorije
        if (!uporabnik.jeAdministrator()) {
            return napaka(HttpStatus.FORBIDDEN, "Kategorije lahko briše samo administrator");
        }

        // 2. Kategorija mora obstajati
        if (!kategorijaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // 3. Kategorije, ki jo uporablja strošek, ne smemo izbrisati
        if (strosekRepository.existsByKategorijaId(id)) {
            return napaka(HttpStatus.CONFLICT,
                    "Kategorije ni mogoče izbrisati, ker jo uporabljajo stroški");
        }

        kategorijaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}