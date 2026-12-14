package jar.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jar.config.PrijavaInterceptor;
import jar.dto.PorabaKategorije;
import jar.dto.PorabaMeseca;
import jar.dto.PovzetekStatistike;
import jar.model.Uporabnik;
import jar.repository.KategorijaRepository;
import jar.repository.StrosekRepository;
import jar.service.IzracunStatistike;
import jar.service.NeveljavnoObdobjeException;
import jar.service.Obdobje;

@RestController
@RequestMapping("/api/statistika")
@Tag(name = "Statistika", description = "Statistika porabe po obdobjih, kategorijah in mesecih (US7)")
public class StatistikaController {

    static final String NAPAKA_OBLIKA_DATUMA = "Datum mora biti v obliki LLLL-MM-DD";

    private final StrosekRepository strosekRepository;
    private final KategorijaRepository kategorijaRepository;

    public StatistikaController(StrosekRepository strosekRepository, KategorijaRepository kategorijaRepository) {
        this.strosekRepository = strosekRepository;
        this.kategorijaRepository = kategorijaRepository;
    }

    @Operation(summary = "Povzetek porabe v obdobju",
               description = "Vrne skupno porabo, število stroškov in povprečno dnevno porabo prijavljenega uporabnika. "
                       + "Obe meji obdobja sta vključeni.")
    @ApiResponse(responseCode = "200", description = "Povzetek obdobja")
    @ApiResponse(responseCode = "400", description = "Manjkajoč ali neveljaven datum ali začetni datum po končnem")
    @GetMapping("/povzetek")
    public PovzetekStatistike povzetek(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma,
            @Parameter(hidden = true) @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {
        Obdobje obdobje = new Obdobje(od, doDatuma);
        Object[] vrstica = strosekRepository.povzetekObdobja(uporabnik.getId(), obdobje.od(), obdobje.doDatuma()).get(0);
        double skupaj = ((Number) vrstica[0]).doubleValue();
        long stevilo = ((Number) vrstica[1]).longValue();
        return IzracunStatistike.povzetek(obdobje, skupaj, stevilo);
    }

    @Operation(summary = "Poraba po mesecih",
               description = "Vrne porabo prijavljenega uporabnika za vsak mesec v obdobju. "
                       + "Mesec brez stroškov ima znesek 0. Obe meji obdobja sta vključeni.")
    @ApiResponse(responseCode = "200", description = "Poraba po mesecih, urejena po času")
    @ApiResponse(responseCode = "400", description = "Manjkajoč ali neveljaven datum ali začetni datum po končnem")
    @GetMapping("/po-mesecih")
    public List<PorabaMeseca> poMesecih(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma,
            @RequestParam(required = false) Long kategorijaId,
            @Parameter(hidden = true) @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {
        Obdobje obdobje = new Obdobje(od, doDatuma);
        List<Object[]> vrstice = strosekRepository.porabaPoMesecih(
                uporabnik.getId(), obdobje.od(), obdobje.doDatuma(), kategorijaId);
        return IzracunStatistike.poMesecih(obdobje, vrstice);
    }

    @Operation(summary = "Poraba po kategorijah",
           description = "Vrne porabo prijavljenega uporabnika po kategorijah za obdobje, "
                   + "razvrščeno od največjega do najmanjšega zneska. Obe meji obdobja sta vključeni.")
    @ApiResponse(responseCode = "200", description = "Poraba po kategorijah, urejena padajoče po znesku")
    @ApiResponse(responseCode = "400", description = "Manjkajoč ali neveljaven datum ali začetni datum po končnem")
    @GetMapping("/kategorije")
    public List<PorabaKategorije> poKategorijah(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma,
            @Parameter(hidden = true) @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {
    Obdobje obdobje = new Obdobje(od, doDatuma);
    List<Object[]> vrstice = strosekRepository.porabaPoKategorijah(
            uporabnik.getId(), obdobje.od(), obdobje.doDatuma());
    return IzracunStatistike.poKategorijah(vrstice);
}

    @ExceptionHandler(NeveljavnoObdobjeException.class)
    public ResponseEntity<Map<String, String>> neveljavnoObdobje(NeveljavnoObdobjeException napaka) {
        return ResponseEntity.badRequest().body(Map.of("napaka", napaka.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> napacnaOblikaDatuma() {
        return ResponseEntity.badRequest().body(Map.of("napaka", NAPAKA_OBLIKA_DATUMA));
    }
}