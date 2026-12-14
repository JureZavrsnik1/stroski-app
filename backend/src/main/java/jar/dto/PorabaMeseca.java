package jar.dto;

// Poraba v enem mesecu (ena točka na grafu porabe po mesecih)
public record PorabaMeseca(
        int leto,
        int mesec,
        double skupaj) {
}