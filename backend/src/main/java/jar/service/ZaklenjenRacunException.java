package jar.service;

public class ZaklenjenRacunException extends RuntimeException {

    public ZaklenjenRacunException(String sporocilo) {
        super(sporocilo);
    }
}
