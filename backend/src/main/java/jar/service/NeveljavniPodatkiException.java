package jar.service;

import java.util.Map;

public class NeveljavniPodatkiException extends RuntimeException {

    private final Map<String, String> napake;

    public NeveljavniPodatkiException(Map<String, String> napake) {
        super("Neveljavni podatki");
        this.napake = napake;
    }

    public Map<String, String> getNapake() {
        return napake;
    }
}
