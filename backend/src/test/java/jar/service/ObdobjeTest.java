package jar.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Obdobje – preverjanje začetnega in končnega datuma (US7)")
class ObdobjeTest {

    private static final LocalDate PRVI_DECEMBER = LocalDate.of(2026, 12, 1);
    private static final LocalDate ZADNJI_DECEMBER = LocalDate.of(2026, 12, 31);

    @Test
    @DisplayName("Začetni datum pred končnim je veljaven")
    void veljavnoObdobje() {
        Obdobje obdobje = new Obdobje(PRVI_DECEMBER, ZADNJI_DECEMBER);

        assertEquals(PRVI_DECEMBER, obdobje.od());
        assertEquals(ZADNJI_DECEMBER, obdobje.doDatuma());
    }

    @Test
    @DisplayName("En dan (začetni datum enak končnemu) je veljavno obdobje")
    void enDan() {
        assertDoesNotThrow(() -> new Obdobje(PRVI_DECEMBER, PRVI_DECEMBER));
    }

    @Test
    @DisplayName("Začetni datum po končnem vrne napako")
    void zacetekPoKoncu() {
        NeveljavnoObdobjeException napaka = assertThrows(NeveljavnoObdobjeException.class,
                () -> new Obdobje(ZADNJI_DECEMBER, PRVI_DECEMBER));

        assertEquals(Obdobje.NAPAKA_OBDOBJE, napaka.getMessage());
    }

    @Test
    @DisplayName("Manjkajoč datum vrne napako")
    void manjkajocDatum() {
        NeveljavnoObdobjeException napaka = assertThrows(NeveljavnoObdobjeException.class,
                () -> new Obdobje(null, ZADNJI_DECEMBER));

        assertEquals(Obdobje.NAPAKA_MANJKA, napaka.getMessage());
    }

    @Test
    @DisplayName("Število dni vključuje obe meji obdobja")
    void steviloDniDecember() {
        assertEquals(31, new Obdobje(PRVI_DECEMBER, ZADNJI_DECEMBER).steviloDni());
    }

    @Test
    @DisplayName("Obdobje enega dne ima 1 dan")
    void steviloDniEnDan() {
        assertEquals(1, new Obdobje(PRVI_DECEMBER, PRVI_DECEMBER).steviloDni());
    }
}
