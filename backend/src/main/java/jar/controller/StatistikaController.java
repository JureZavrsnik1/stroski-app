package jar.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jar.repository.KategorijaRepository;
import jar.repository.StrosekRepository;
import jar.service.NeveljavnoObdobjeException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/statistika")
@Tag(name = "Statistika", description = "Statistika porabe po obdobjih, kategorijah in mesecih (US7)")
public class StatistikaController {

    private final StrosekRepository strosekRepository;
    private final KategorijaRepository kategorijaRepository;

    public StatistikaController(StrosekRepository strosekRepository, KategorijaRepository kategorijaRepository) {
        this.strosekRepository = strosekRepository;
        this.kategorijaRepository = kategorijaRepository;
    }

    @ExceptionHandler(NeveljavnoObdobjeException.class)
    public ResponseEntity<Map<String, String>> neveljavnoObdobje(NeveljavnoObdobjeException napaka) {
        return ResponseEntity.badRequest().body(Map.of("napaka", napaka.getMessage()));
    }
}
