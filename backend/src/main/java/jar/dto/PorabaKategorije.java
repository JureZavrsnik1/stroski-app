package jar.dto;

//Poraba v eni kategoriji za izbrano obdobje

public record PorabaKategorije(
    Long kategorijaId,
    String kategorija,
    double znesek,
    double delez

) {

}
