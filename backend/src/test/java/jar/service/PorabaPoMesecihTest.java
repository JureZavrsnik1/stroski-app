package jar.service;

import jar.dto.PorabaMeseca;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("IzracunStatistike – poraba po mesecih (T3)")
class PorabaPoMesecihTest {

    // Vrstica, kot jo vrne poizvedba porabaPoMesecih: leto, mesec, seštevek
    private static Object[] vrstica(int leto, int mesec, double znesek) {
        return new Object[]{leto, mesec, znesek};
    }

    @Test
    @DisplayName("Mesec brez stroškov dobi znesek 0")
    void mesecBrezStroskovImaNic() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 31));
        List<Object[]> vrstice = List.of(vrstica(2026, 10, 100.0), vrstica(2026, 12, 50.5));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(List.of(
                new PorabaMeseca(2026, 10, 100.0, null),
                new PorabaMeseca(2026, 11, 0.0, -100.0),
                new PorabaMeseca(2026, 12, 50.5, null)), rezultat);
    }

    @Test
    @DisplayName("Brez stroškov v obdobju so vsi meseci 0 in brez spremembe")
    void brezStroskovSoVsiMeseciNic() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, List.of());

        assertEquals(List.of(
                new PorabaMeseca(2026, 11, 0.0, null),
                new PorabaMeseca(2026, 12, 0.0, null)), rezultat);
    }

    @Test
    @DisplayName("Obdobje znotraj enega meseca vrne en mesec brez spremembe")
    void obdobjeVEnemMesecu() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 20));
        List<Object[]> vrstice = List.<Object[]>of(vrstica(2026, 12, 150.5));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(List.of(new PorabaMeseca(2026, 12, 150.5, null)), rezultat);
    }

    @Test
    @DisplayName("Obdobje čez novo leto pravilno preide iz decembra v januar")
    void obdobjeCezNovoLeto() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 11, 15), LocalDate.of(2027, 2, 15));
        List<Object[]> vrstice = List.of(vrstica(2026, 12, 80.0), vrstica(2027, 1, 20.0));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(List.of(
                new PorabaMeseca(2026, 11, 0.0, null),
                new PorabaMeseca(2026, 12, 80.0, null),
                new PorabaMeseca(2027, 1, 20.0, -75.0),
                new PorabaMeseca(2027, 2, 0.0, -100.0)), rezultat);
    }

    @Test
    @DisplayName("Znesek meseca je zaokrožen na dve decimalki")
    void zneskeZaokrozi() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        List<Object[]> vrstice = List.<Object[]>of(vrstica(2026, 12, 10.006));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(10.01, rezultat.get(0).skupaj());
    }

    @Test
    @DisplayName("Sprememba glede na prejšnji mesec je izračunana v odstotkih")
    void spremembaGledeNaPrejsnjiMesec() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 31));
        List<Object[]> vrstice = List.of(
                vrstica(2026, 10, 100.0), vrstica(2026, 11, 150.0), vrstica(2026, 12, 75.0));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(List.of(
                new PorabaMeseca(2026, 10, 100.0, null),
                new PorabaMeseca(2026, 11, 150.0, 50.0),
                new PorabaMeseca(2026, 12, 75.0, -50.0)), rezultat);
    }

    @Test
    @DisplayName("Sprememba je zaokrožena na eno decimalko")
    void spremembaJeZaokrozena() {
        Obdobje obdobje = new Obdobje(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31));
        List<Object[]> vrstice = List.of(vrstica(2026, 11, 3.0), vrstica(2026, 12, 4.0));

        List<PorabaMeseca> rezultat = IzracunStatistike.poMesecih(obdobje, vrstice);

        assertEquals(33.3, rezultat.get(1).sprememba());
    }
}