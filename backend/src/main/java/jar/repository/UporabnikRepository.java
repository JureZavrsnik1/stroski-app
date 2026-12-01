package jar.repository;

import jar.model.Uporabnik;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UporabnikRepository extends JpaRepository<Uporabnik, Long> {

    Optional<Uporabnik> findByUporabniskoImeIgnoreCase(String uporabniskoIme);

    Optional<Uporabnik> findByEmailIgnoreCase(String email);

    boolean existsByUporabniskoImeIgnoreCase(String uporabniskoIme);

    boolean existsByEmailIgnoreCase(String email);
}
