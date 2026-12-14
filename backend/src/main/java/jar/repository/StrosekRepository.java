package jar.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jar.model.Strosek;

public interface StrosekRepository extends JpaRepository<Strosek, Long> {

    
    @Query("SELECT s FROM Strosek s LEFT JOIN s.kategorija k " +
           "WHERE s.uporabnik.id = :uporabnikId " +
           "AND LOWER(s.naziv) LIKE LOWER(CONCAT('%', :iskanje, '%')) " +
           "AND (:kategorijaId IS NULL OR k.id = :kategorijaId)")
    Page<Strosek> poisci(@Param("uporabnikId") Long uporabnikId,
                         @Param("iskanje") String iskanje,
                         @Param("kategorijaId") Long kategorijaId,
                         Pageable pageable);

    @Query("SELECT s.kategorija.id, s.kategorija.naziv, SUM(s.znesek) FROM Strosek s " +
           "WHERE s.uporabnik.id = :uporabnikId " +
           "AND s.datum BETWEEN :od AND :doDatuma AND s.kategorija IS NOT NULL " +
           "GROUP BY s.kategorija.id, s.kategorija.naziv")
    List<Object[]> porabaPoKategorijah(@Param("uporabnikId") Long uporabnikId,
                                       @Param("od") LocalDate od,
                                       @Param("doDatuma") LocalDate doDatuma);

    @Query("SELECT COALESCE(SUM(s.znesek), 0), COUNT(s) FROM Strosek s " +
           "WHERE s.uporabnik.id = :uporabnikId AND s.datum BETWEEN :od AND :doDatuma")
    List<Object[]> povzetekObdobja(@Param("uporabnikId") Long uporabnikId,
                                   @Param("od") LocalDate od,
                                   @Param("doDatuma") LocalDate doDatuma);

    // Seštevek porabe po mesecih za uporabnika v danem obdobju;
    // če je kategorijaId podan, se upoštevajo samo stroški te kategorije
    @Query("SELECT YEAR(s.datum), MONTH(s.datum), SUM(s.znesek) FROM Strosek s " +
           "LEFT JOIN s.kategorija k " +
           "WHERE s.uporabnik.id = :uporabnikId " +
           "AND s.datum BETWEEN :od AND :doDatuma " +
           "AND (:kategorijaId IS NULL OR k.id = :kategorijaId) " +
           "GROUP BY YEAR(s.datum), MONTH(s.datum) " +
           "ORDER BY YEAR(s.datum), MONTH(s.datum)")
    List<Object[]> porabaPoMesecih(@Param("uporabnikId") Long uporabnikId,
                                   @Param("od") LocalDate od,
                                   @Param("doDatuma") LocalDate doDatuma,
                                   @Param("kategorijaId") Long kategorijaId);

    List<Strosek> findAllByUporabnikId(Long uporabnikId);

    Optional<Strosek> findByIdAndUporabnikId(Long id, Long uporabnikId);

    // Ali obstaja vsaj en strošek, ki uporablja to kategorijo? (za preprečitev brisanja)
    boolean existsByKategorijaId(Long kategorijaId);
}