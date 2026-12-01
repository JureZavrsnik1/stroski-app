package jar.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Seja {

    @Id
    private String zeton;

    @ManyToOne
    @JoinColumn(name = "uporabnik_id", nullable = false)
    private Uporabnik uporabnik;

    private LocalDateTime ustvarjena;

    private LocalDateTime poteceOb;

    public Seja() {
    }

    public Seja(String zeton, Uporabnik uporabnik, LocalDateTime ustvarjena, LocalDateTime poteceOb) {
        this.zeton = zeton;
        this.uporabnik = uporabnik;
        this.ustvarjena = ustvarjena;
        this.poteceOb = poteceOb;
    }

    public String getZeton() {
        return zeton;
    }

    public Uporabnik getUporabnik() {
        return uporabnik;
    }

    public LocalDateTime getUstvarjena() {
        return ustvarjena;
    }

    public LocalDateTime getPoteceOb() {
        return poteceOb;
    }

    public boolean jePotekla(LocalDateTime zdaj) {
        return !zdaj.isBefore(poteceOb);
    }
}
