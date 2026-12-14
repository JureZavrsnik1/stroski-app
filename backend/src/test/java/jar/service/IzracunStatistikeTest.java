package jar.service;

import jar.dto.PovzetekStatistike;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("IzracunStatistike – izračuni statistike porabe (US7)")
class IzracunStatistikeTest {

    private static final Obdobje DECEMBER = new Obdobje(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

    @Nested
    @DisplayName("Povzetek obdobja (T1)")
    class Povzetek {

        @Test
        @DisplayName("Povzetek vsebuje obdobje, skupno porabo, število stroškov in povprečje na dan")
        void povzetekDecembra() {
            PovzetekStatistike povzetek = IzracunStatistike.povzetek(DECEMBER, 512.40, 31);

            assertAll(
                    () -> assertEquals(LocalDate.of(2026, 12, 1), povzetek.od()),
                    () -> assertEquals(LocalDate.of(2026, 12, 31), povzetek.doDatuma()),
                    () -> assertEquals(512.40, povzetek.skupaj()),
                    () -> assertEquals(31, povzetek.steviloStroskov()),
                    () -> assertEquals(16.53, povzetek.povprecjeNaDan()));
        }

        @Test
        @DisplayName("Prazno obdobje ima skupno porabo in povprečje 0")
        void praznoObdobje() {
            PovzetekStatistike povzetek = IzracunStatistike.povzetek(DECEMBER, 0, 0);

            assertEquals(0.0, povzetek.skupaj());
            assertEquals(0, povzetek.steviloStroskov());
            assertEquals(0.0, povzetek.povprecjeNaDan());
        }

        @Test
        @DisplayName("Pri obdobju enega dne je povprečje enako skupni porabi")
        void enDan() {
            Obdobje enDan = new Obdobje(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 14));

            assertEquals(42.50, IzracunStatistike.povzetek(enDan, 42.50, 3).povprecjeNaDan());
        }

        @ParameterizedTest(name = "[{index}] skupaj {0} € v {1} dneh → {2} € na dan")
        @CsvSource({"100, 3, 33.33", "200, 3, 66.67", "10.006, 1, 10.01", "1, 7, 0.14"})
        @DisplayName("Povprečje je zaokroženo na dve decimalki")
        void zaokrozevanjePovprecja(double skupaj, int dni, double pricakovano) {
            Obdobje obdobje = new Obdobje(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, dni));

            assertEquals(pricakovano, IzracunStatistike.povzetek(obdobje, skupaj, 1).povprecjeNaDan());
        }
    }
}
