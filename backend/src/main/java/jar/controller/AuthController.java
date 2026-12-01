package jar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jar.config.PrijavaInterceptor;
import jar.dto.PrijavaOdgovor;
import jar.dto.PrijavaZahteva;
import jar.dto.RegistracijaZahteva;
import jar.model.Uporabnik;
import jar.service.NeuspesnaPrijavaException;
import jar.service.NeveljavniPodatkiException;
import jar.service.UporabnikService;
import jar.service.ZaklenjenRacunException;
import jar.service.ZasedenoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Avtentikacija", description = "Registracija, prijava in odjava uporabnikov (US3, US4)")
public class AuthController {

    private final UporabnikService uporabnikService;

    public AuthController(UporabnikService uporabnikService) {
        this.uporabnikService = uporabnikService;
    }

    @Operation(summary = "Registrira nov uporabniški račun")
    @ApiResponse(responseCode = "201", description = "Račun ustvarjen")
    @ApiResponse(responseCode = "400", description = "Neveljavni podatki")
    @ApiResponse(responseCode = "409", description = "Uporabniško ime ali e-pošta je že v uporabi")
    @PostMapping("/registracija")
    public ResponseEntity<Uporabnik> registriraj(@RequestBody RegistracijaZahteva zahteva) {
        return ResponseEntity.status(HttpStatus.CREATED).body(uporabnikService.registriraj(zahteva));
    }

    @Operation(summary = "Prijavi uporabnika in vrne žeton seje",
               description = "Prijava z uporabniškim imenom ali e-pošto. Po 5 neuspešnih prijavah se račun zaklene za 15 minut.")
    @ApiResponse(responseCode = "200", description = "Prijava uspela")
    @ApiResponse(responseCode = "400", description = "Prazno polje")
    @ApiResponse(responseCode = "401", description = "Napačno uporabniško ime ali geslo")
    @ApiResponse(responseCode = "423", description = "Račun je začasno zaklenjen")
    @PostMapping("/prijava")
    public PrijavaOdgovor prijavi(@RequestBody PrijavaZahteva zahteva) {
        return uporabnikService.prijavi(zahteva);
    }

    @Operation(summary = "Odjavi uporabnika in razveljavi žeton")
    @ApiResponse(responseCode = "204", description = "Odjava uspela")
    @PostMapping("/odjava")
    public ResponseEntity<Void> odjavi(HttpServletRequest zahteva) {
        uporabnikService.odjavi(PrijavaInterceptor.zetonIzZahteve(zahteva));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Vrne podatke prijavljenega uporabnika")
    @ApiResponse(responseCode = "200", description = "Prijavljen uporabnik")
    @ApiResponse(responseCode = "401", description = "Uporabnik ni prijavljen")
    @GetMapping("/jaz")
    public Uporabnik jaz(@Parameter(hidden = true)
                         @RequestAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK) Uporabnik uporabnik) {
        return uporabnik;
    }

    @ExceptionHandler(NeveljavniPodatkiException.class)
    public ResponseEntity<Map<String, Object>> neveljavniPodatki(NeveljavniPodatkiException napaka) {
        return ResponseEntity.badRequest().body(Map.of("napake", napaka.getNapake()));
    }

    @ExceptionHandler(ZasedenoException.class)
    public ResponseEntity<Map<String, String>> zasedeno(ZasedenoException napaka) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("napaka", napaka.getMessage()));
    }

    @ExceptionHandler(NeuspesnaPrijavaException.class)
    public ResponseEntity<Map<String, String>> neuspesnaPrijava(NeuspesnaPrijavaException napaka) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("napaka", napaka.getMessage()));
    }

    @ExceptionHandler(ZaklenjenRacunException.class)
    public ResponseEntity<Map<String, String>> zaklenjenRacun(ZaklenjenRacunException napaka) {
        return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("napaka", napaka.getMessage()));
    }
}
