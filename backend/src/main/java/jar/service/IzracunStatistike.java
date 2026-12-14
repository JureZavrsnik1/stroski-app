package jar.service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jar.dto.PorabaKategorije;
import jar.dto.PorabaMeseca;
import jar.dto.PovzetekStatistike;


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

    public static List<PorabaKategorije> poKategorijah(List<Object[]> vrstice) {
    if (vrstice == null || vrstice.isEmpty()) {
        return List.of();
    }

    double skupaj = 0;
    for (Object[] v : vrstice) {
        skupaj += ((Number) v[2]).doubleValue();
    }

    List<PorabaKategorije> rezultat = new ArrayList<>();
    for (Object[] v : vrstice) {
        Long id = ((Number) v[0]).longValue();
        String naziv = (String) v[1];
        double znesek = ((Number) v[2]).doubleValue();
        double delez = skupaj == 0 ? 0 : Math.round((znesek / skupaj * 100) * 10.0) / 10.0;
        rezultat.add(new PorabaKategorije(id, naziv, znesek, delez));
    }

    rezultat.sort((a, b) -> Double.compare(b.znesek(), a.znesek()));
    return rezultat;
    }


    static double zaokrozi(double znesek) {
        return Math.round(znesek * 100) / 100.0;
    }

    static double zaokroziNaDecimalko(double vrednost) {
        return Math.round(vrednost * 10) / 10.0;
    }
}