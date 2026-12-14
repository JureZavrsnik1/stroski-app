package jar.service;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import jar.dto.PorabaKategorije;
import jar.dto.PovzetekStatistike;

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

    @Nested
    @DisplayName("Poraba po kategorijah")
    class PoKategorijah {

        @Test
        @DisplayName("Prazno obdobje vrne prazen seznam")
        void praznoObdobje() {
            List<PorabaKategorije> rezultat = IzracunStatistike.poKategorijah(List.of());
            assertTrue(rezultat.isEmpty());
        }

        @Test
        @DisplayName("Null vhod vrne prazen seznam")
        void nullVhod() {
            List<PorabaKategorije> rezultat = IzracunStatistike.poKategorijah(null); 
            assertTrue(rezultat.isEmpty());
        }

        @Test
        @DisplayName("Razvrsti padajoče po znesku in izračuna deleže")
        void razvrstiInIzracunaDelez() {
            List<Object[]> vrstice = List.of(
                    new Object[]{1L, "Hrana", 210.50},
                    new Object[]{3L, "Prevoz", 98.00},
                    new Object[]{2L, "Zabava", 203.50}
            );

            List<PorabaKategorije> rezultat = IzracunStatistike.poKategorijah(vrstice);

            assertAll(
                    () -> assertEquals(3, rezultat.size()),
                    () -> assertEquals("Hrana", rezultat.get(0).kategorija()),
                    () -> assertEquals("Zabava", rezultat.get(1).kategorija()),
                    () -> assertEquals("Prevoz", rezultat.get(2).kategorija()),
                    () -> assertEquals(41.1, rezultat.get(0).delez(), 0.05)
            );
        }

        @Test
        @DisplayName("Deleži se seštejejo v ~100 %")
        void deleziVsotaOkoli100() {
            List<Object[]> vrstice = List.of(
                    new Object[]{1L, "Hrana", 210.50},
                    new Object[]{2L, "Zabava", 203.50},
                    new Object[]{3L, "Prevoz", 98.00}
            );

            List<PorabaKategorije> rezultat = IzracunStatistike.poKategorijah(vrstice);
            double vsota = rezultat.stream().mapToDouble(PorabaKategorije::delez).sum();

            assertEquals(100.0, vsota, 0.2);
        }

        @Test
        @DisplayName("Delež je zaokrožen na eno decimalko")
        void zaokrozevanjeNaEnoDecimalko() {
            List<Object[]> vrstice = List.of(
                    new Object[]{1L, "A", 1.0},
                    new Object[]{2L, "B", 1.0},
                    new Object[]{3L, "C", 1.0}
            );

            List<PorabaKategorije> rezultat = IzracunStatistike.poKategorijah(vrstice);

            assertAll(
                    () -> assertEquals(33.3, rezultat.get(0).delez(), 0.05),
                    () -> assertEquals(33.3, rezultat.get(1).delez(), 0.05),
                    () -> assertEquals(33.3, rezultat.get(2).delez(), 0.05)
            );
        }
    }
}
