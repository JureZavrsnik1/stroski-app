package jar.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "proracun_uporabnika",
       uniqueConstraints = @UniqueConstraint(columnNames = {"uporabnik_id", "kategorija_id"}))
public class Proracun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "kategorija_id", nullable = false)
    private Kategorija kategorija;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "uporabnik_id", nullable = false)
    private Uporabnik uporabnik;

    private double znesek;

    public Proracun() {
    }

    public Proracun(Uporabnik uporabnik, Kategorija kategorija, double znesek) {
        this.uporabnik = uporabnik;
        this.kategorija = kategorija;
        this.znesek = znesek;
    }

    public Long getId() {
        return id;
    }

    public Kategorija getKategorija() {
        return kategorija;
    }

    public void setKategorija(Kategorija kategorija) {
        this.kategorija = kategorija;
    }

    public Uporabnik getUporabnik() {
        return uporabnik;
    }

    public void setUporabnik(Uporabnik uporabnik) {
        this.uporabnik = uporabnik;
    }

    public double getZnesek() {
        return znesek;
    }

    public void setZnesek(double znesek) {
        this.znesek = znesek;
    }
}
