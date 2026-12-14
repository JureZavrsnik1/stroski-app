package jar.dto;

// Poraba v enem mesecu (ena točka na grafu porabe po mesecih).
// sprememba = sprememba porabe glede na prejšnji mesec v %;
// je null pri prvem mesecu in kadar je bila poraba prejšnjega meseca 0
public record PorabaMeseca(
        int leto,
        int mesec,
        double skupaj,
        Double sprememba) {
}