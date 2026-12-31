package tn.fst.spring.livraisoncolis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface LivreurRepository extends JpaRepository<Livreur, Long> {

    Optional<Livreur> findByCin(String cin);

    List<Livreur> findByDisponibleTrue();

    @Query("""
            SELECT l FROM Livreur l
            WHERE l.disponible = true
              AND NOT EXISTS (
                  SELECT t.idTournee FROM Tournee t
                  WHERE t.livreur = l
                    AND t.dateTournee = :date
                    AND t.statutTournee <> tn.fst.spring.livraisoncolis.entity.StatutTournee.ANNULEE)
            """)
    List<Livreur> disponiblesLe(@Param("date") LocalDate date);
}
