package jar.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Obdobje(LocalDate od, LocalDate doDatuma) {

    public static final String NAPAKA_OBDOBJE = "Začetni datum ne sme biti po končnem";
    public static final String NAPAKA_MANJKA = "Začetni in končni datum sta obvezna";

    public Obdobje {
        if (od == null || doDatuma == null) {
            throw new NeveljavnoObdobjeException(NAPAKA_MANJKA);
        }
        if (od.isAfter(doDatuma)) {
            throw new NeveljavnoObdobjeException(NAPAKA_OBDOBJE);
        }
    }

    public long steviloDni() {
        return ChronoUnit.DAYS.between(od, doDatuma) + 1;
    }
}
