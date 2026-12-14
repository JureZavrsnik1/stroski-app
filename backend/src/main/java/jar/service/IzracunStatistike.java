package jar.service;

import jar.dto.PorabaMeseca;
import jar.dto.PovzetekStatistike;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class IzracunStatistike {

    private IzracunStatistike() {
    }

    public static PovzetekStatistike povzetek(Obdobje obdobje, double skupaj, long steviloStroskov) {
        double povprecje = zaokrozi(skupaj / obdobje.steviloDni());
        return new PovzetekStatistike(obdobje.od(), obdobje.doDatuma(),
                zaokrozi(skupaj), steviloStroskov, povprecje);
    }

    // Vrne porabo za vsak mesec v obdobju (mesec brez stroškov dobi znesek 0)
    // in spremembo glede na prejšnji mesec v %
    public static List<PorabaMeseca> poMesecih(Obdobje obdobje, List<Object[]> vrstice) {
        // poraba, ki jo je vrnila poizvedba, shranjena po mesecih
        Map<YearMonth, Double> porabaPoMesecih = new HashMap<>();
        for (Object[] vrstica : vrstice) {
            YearMonth mesec = YearMonth.of(((Number) vrstica[0]).intValue(), ((Number) vrstica[1]).intValue());
            porabaPoMesecih.put(mesec, ((Number) vrstica[2]).doubleValue());
        }

        // gremo skozi vse mesece od začetka do konca obdobja
        List<PorabaMeseca> rezultat = new ArrayList<>();
        Double prejsnjiMesec = null; // poraba prejšnjega meseca; pri prvem mesecu je null
        YearMonth zadnjiMesec = YearMonth.from(obdobje.doDatuma());
        for (YearMonth mesec = YearMonth.from(obdobje.od());
             !mesec.isAfter(zadnjiMesec);
             mesec = mesec.plusMonths(1)) {
            double skupaj = porabaPoMesecih.getOrDefault(mesec, 0.0);

            // sprememba se izračuna samo, če je prejšnji mesec imel porabo (sicer bi delili z 0)
            Double sprememba = null;
            if (prejsnjiMesec != null && prejsnjiMesec > 0) {
                sprememba = zaokroziNaDecimalko((skupaj - prejsnjiMesec) / prejsnjiMesec * 100);
            }

            rezultat.add(new PorabaMeseca(mesec.getYear(), mesec.getMonthValue(), zaokrozi(skupaj), sprememba));
            prejsnjiMesec = skupaj;
        }
        return rezultat;
    }

    static double zaokrozi(double znesek) {
        return Math.round(znesek * 100) / 100.0;
    }

    static double zaokroziNaDecimalko(double vrednost) {
        return Math.round(vrednost * 10) / 10.0;
    }
}