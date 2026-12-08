package jar.config;

import jar.model.Uporabnik;
import jar.service.UporabnikService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Enotni testi za preverjanje prijave pred zahtevami na /api/** (US4, AC6).
 * Odgovoren: Samuel Perovšek
 *
 * Interceptor se kliče neposredno z lažno HTTP zahtevo (MockHttpServletRequest),
 * UporabnikService pa je nadomeščen z Mockito objektom, zato se Spring ne zažene.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PrijavaInterceptor – dostop samo s prijavo")
class PrijavaInterceptorTest {

    @Mock
    private UporabnikService uporabnikService;

    // Mockito ustvari interceptor in vanj vstavi lažni UporabnikService.
    @InjectMocks
    private PrijavaInterceptor interceptor;

    private final MockHttpServletResponse odgovor = new MockHttpServletResponse();

    @Test
    @DisplayName("Veljaven žeton: zahteva se nadaljuje, uporabnik se shrani v zahtevo")
    void veljavenZetonSpustiZahtevo() throws Exception {
        Uporabnik ana = new Uporabnik("ana", "ana@mail.si", "hash");
        when(uporabnikService.poisciPoZetonu("abc")).thenReturn(Optional.of(ana));
        MockHttpServletRequest zahteva = new MockHttpServletRequest("GET", "/api/strosek");
        zahteva.addHeader("Authorization", "Bearer abc");

        assertTrue(interceptor.preHandle(zahteva, odgovor, null));
        // krmilniki preberejo prijavljenega uporabnika iz tega atributa
        assertSame(ana, zahteva.getAttribute(PrijavaInterceptor.PRIJAVLJEN_UPORABNIK));
    }

    @Test
    @DisplayName("Brez žetona: odgovor 401 s sporočilom »Prijava je potrebna«")
    void brezZetonaVrne401() throws Exception {
        when(uporabnikService.poisciPoZetonu(null)).thenReturn(Optional.empty());
        MockHttpServletRequest zahteva = new MockHttpServletRequest("GET", "/api/strosek");

        assertFalse(interceptor.preHandle(zahteva, odgovor, null));
        assertEquals(401, odgovor.getStatus());
        assertEquals("{\"napaka\":\"Prijava je potrebna\"}", odgovor.getContentAsString());
    }

    @Test
    @DisplayName("Zahteva OPTIONS (CORS preverjanje brskalnika) gre skozi brez žetona")
    void optionsZahtevaGreSkozi() throws Exception {
        MockHttpServletRequest zahteva = new MockHttpServletRequest("OPTIONS", "/api/strosek");

        assertTrue(interceptor.preHandle(zahteva, odgovor, null));
        verifyNoInteractions(uporabnikService);
    }

    // Prva vrednost je glava Authorization, druga pričakovani žeton. NULL pomeni, da glave/žetona ni.
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @CsvSource(value = {
            "Bearer abc,         abc",
            "'Bearer   abc  ',   abc",
            "bearer abc,         abc",
            "BEARER abc,         abc",
            "Basic abc,          NULL",
            "abc,                NULL",
            "NULL,               NULL"
    }, nullValues = "NULL")
    @DisplayName("Branje žetona iz glave Authorization")
    void zetonIzGlave(String glava, String pricakovanZeton) {
        MockHttpServletRequest zahteva = new MockHttpServletRequest("GET", "/api/strosek");
        if (glava != null) {
            zahteva.addHeader("Authorization", glava);
        }

        assertEquals(pricakovanZeton, PrijavaInterceptor.zetonIzZahteve(zahteva));
    }
}
