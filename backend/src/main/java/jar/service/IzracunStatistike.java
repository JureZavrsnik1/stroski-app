package jar.service;

import jar.dto.PovzetekStatistike;

public final class IzracunStatistike {

    private IzracunStatistike() {
    }

    public static PovzetekStatistike povzetek(Obdobje obdobje, double skupaj, long steviloStroskov) {
        double povprecje = zaokrozi(skupaj / obdobje.steviloDni());
        return new PovzetekStatistike(obdobje.od(), obdobje.doDatuma(),
                zaokrozi(skupaj), steviloStroskov, povprecje);
    }

    static double zaokrozi(double znesek) {
        return Math.round(znesek * 100) / 100.0;
    }
}
