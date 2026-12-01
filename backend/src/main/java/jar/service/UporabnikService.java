package jar.service;

import jar.dto.PrijavaOdgovor;
import jar.dto.PrijavaZahteva;
import jar.dto.RegistracijaZahteva;
import jar.model.Seja;
import jar.model.Uporabnik;
import jar.repository.SejaRepository;
import jar.repository.UporabnikRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UporabnikService {

    public static final int NAJVEC_NEUSPESNIH_PRIJAV = 5;
    public static final Duration TRAJANJE_ZAKLEPA = Duration.ofMinutes(15);
    public static final Duration TRAJANJE_SEJE = Duration.ofHours(8);
    public static final String NAPACNI_PODATKI = "Napačno uporabniško ime ali geslo";
    public static final String ZAKLENJEN_RACUN =
            "Račun je zaradi preveč neuspešnih prijav začasno zaklenjen. Poskusite znova čez 15 minut.";

    private static final Pattern VZOREC_IMENA = Pattern.compile("^[A-Za-z0-9._-]{3,30}$");
    private static final Pattern VZOREC_EMAILA = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UporabnikRepository uporabnikRepository;
    private final SejaRepository sejaRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final SecureRandom nakljucje = new SecureRandom();

    public UporabnikService(UporabnikRepository uporabnikRepository,
                            SejaRepository sejaRepository,
                            PasswordEncoder passwordEncoder,
                            Clock clock) {
        this.uporabnikRepository = uporabnikRepository;
        this.sejaRepository = sejaRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional
    public Uporabnik registriraj(RegistracijaZahteva zahteva) {
        String ime = obrezi(zahteva.uporabniskoIme());
        String email = obrezi(zahteva.email());
        String geslo = zahteva.geslo() == null ? "" : zahteva.geslo();
        String ponovitev = zahteva.ponovitevGesla() == null ? "" : zahteva.ponovitevGesla();

        Map<String, String> napake = new LinkedHashMap<>();
        if (ime.isEmpty()) {
            napake.put("uporabniskoIme", "Uporabniško ime je obvezno");
        } else if (!VZOREC_IMENA.matcher(ime).matches()) {
            napake.put("uporabniskoIme", "Uporabniško ime mora imeti 3–30 znakov (črke, številke, . _ -)");
        }
        if (email.isEmpty()) {
            napake.put("email", "E-poštni naslov je obvezen");
        } else if (!VZOREC_EMAILA.matcher(email).matches()) {
            napake.put("email", "E-poštni naslov ni veljaven");
        }
        if (geslo.isEmpty()) {
            napake.put("geslo", "Geslo je obvezno");
        } else if (geslo.length() < 8) {
            napake.put("geslo", "Geslo mora imeti vsaj 8 znakov");
        }
        if (ponovitev.isEmpty()) {
            napake.put("ponovitevGesla", "Ponovitev gesla je obvezna");
        } else if (!ponovitev.equals(geslo)) {
            napake.put("ponovitevGesla", "Gesli se ne ujemata");
        }
        if (!napake.isEmpty()) {
            throw new NeveljavniPodatkiException(napake);
        }

        if (uporabnikRepository.existsByUporabniskoImeIgnoreCase(ime)) {
            throw new ZasedenoException("Uporabniško ime je že zasedeno");
        }
        if (uporabnikRepository.existsByEmailIgnoreCase(email)) {
            throw new ZasedenoException("E-poštni naslov je že v uporabi");
        }

        Uporabnik uporabnik = new Uporabnik(ime, email.toLowerCase(Locale.ROOT), passwordEncoder.encode(geslo));
        return uporabnikRepository.save(uporabnik);
    }

    @Transactional(noRollbackFor = {NeuspesnaPrijavaException.class, ZaklenjenRacunException.class})
    public PrijavaOdgovor prijavi(PrijavaZahteva zahteva) {
        String vnos = obrezi(zahteva.uporabniskoImeAliEmail());
        String geslo = zahteva.geslo() == null ? "" : zahteva.geslo();
        if (vnos.isEmpty() || geslo.isEmpty()) {
            throw new NeveljavniPodatkiException(Map.of("prijava", "Vnesite uporabniško ime in geslo"));
        }

        Optional<Uporabnik> najden = vnos.contains("@")
                ? uporabnikRepository.findByEmailIgnoreCase(vnos)
                : uporabnikRepository.findByUporabniskoImeIgnoreCase(vnos);
        if (najden.isEmpty()) {
            throw new NeuspesnaPrijavaException(NAPACNI_PODATKI);
        }

        Uporabnik uporabnik = najden.get();
        LocalDateTime zdaj = LocalDateTime.now(clock);
        if (uporabnik.getZaklenjenDo() != null && zdaj.isBefore(uporabnik.getZaklenjenDo())) {
            throw new ZaklenjenRacunException(ZAKLENJEN_RACUN);
        }

        if (!passwordEncoder.matches(geslo, uporabnik.getGesloHash())) {
            int neuspesne = uporabnik.getNeuspesnePrijave() + 1;
            if (neuspesne >= NAJVEC_NEUSPESNIH_PRIJAV) {
                uporabnik.setNeuspesnePrijave(0);
                uporabnik.setZaklenjenDo(zdaj.plus(TRAJANJE_ZAKLEPA));
            } else {
                uporabnik.setNeuspesnePrijave(neuspesne);
            }
            uporabnikRepository.save(uporabnik);
            throw new NeuspesnaPrijavaException(NAPACNI_PODATKI);
        }

        uporabnik.setNeuspesnePrijave(0);
        uporabnik.setZaklenjenDo(null);
        uporabnikRepository.save(uporabnik);

        String zeton = novZeton();
        sejaRepository.save(new Seja(zeton, uporabnik, zdaj, zdaj.plus(TRAJANJE_SEJE)));
        return new PrijavaOdgovor(zeton, uporabnik.getUporabniskoIme(), uporabnik.getVloga());
    }

    @Transactional
    public void odjavi(String zeton) {
        if (zeton == null || zeton.isBlank()) {
            return;
        }
        sejaRepository.findById(zeton).ifPresent(sejaRepository::delete);
    }

    @Transactional
    public Optional<Uporabnik> poisciPoZetonu(String zeton) {
        if (zeton == null || zeton.isBlank()) {
            return Optional.empty();
        }
        Optional<Seja> seja = sejaRepository.findById(zeton);
        if (seja.isEmpty()) {
            return Optional.empty();
        }
        if (seja.get().jePotekla(LocalDateTime.now(clock))) {
            sejaRepository.delete(seja.get());
            return Optional.empty();
        }
        return Optional.of(seja.get().getUporabnik());
    }

    private String novZeton() {
        byte[] bajti = new byte[32];
        nakljucje.nextBytes(bajti);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bajti);
    }

    private static String obrezi(String vrednost) {
        return vrednost == null ? "" : vrednost.trim();
    }
}
