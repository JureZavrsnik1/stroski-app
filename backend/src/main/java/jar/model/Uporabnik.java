package jar.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class Uporabnik {

    public static final String VLOGA_UPORABNIK = "UPORABNIK";
    public static final String VLOGA_ADMINISTRATOR = "ADMINISTRATOR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String uporabniskoIme;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String gesloHash;

    @Column(nullable = false)
    private String vloga = VLOGA_UPORABNIK;

    @JsonIgnore
    private int neuspesnePrijave;

    @JsonIgnore
    private LocalDateTime zaklenjenDo;

    public Uporabnik() {
    }

    public Uporabnik(String uporabniskoIme, String email, String gesloHash) {
        this.uporabniskoIme = uporabniskoIme;
        this.email = email;
        this.gesloHash = gesloHash;
    }

    public Long getId() {
        return id;
    }

    public String getUporabniskoIme() {
        return uporabniskoIme;
    }

    public void setUporabniskoIme(String uporabniskoIme) {
        this.uporabniskoIme = uporabniskoIme;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGesloHash() {
        return gesloHash;
    }

    public void setGesloHash(String gesloHash) {
        this.gesloHash = gesloHash;
    }

    public String getVloga() {
        return vloga;
    }

    public void setVloga(String vloga) {
        this.vloga = vloga;
    }

    public int getNeuspesnePrijave() {
        return neuspesnePrijave;
    }

    public void setNeuspesnePrijave(int neuspesnePrijave) {
        this.neuspesnePrijave = neuspesnePrijave;
    }

    public LocalDateTime getZaklenjenDo() {
        return zaklenjenDo;
    }

    public void setZaklenjenDo(LocalDateTime zaklenjenDo) {
        this.zaklenjenDo = zaklenjenDo;
    }

    @JsonIgnore
    public boolean jeAdministrator() {
        return VLOGA_ADMINISTRATOR.equals(vloga);
    }
}
