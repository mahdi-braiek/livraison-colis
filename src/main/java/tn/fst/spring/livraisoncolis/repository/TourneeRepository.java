package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.entity.Tournee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.fst.spring.livraisoncolis.entity.StatutTournee;

import java.time.LocalDate;
import java.util.List;

public interface TourneeRepository extends JpaRepository<Tournee, Long> {

    List<Tournee> findByDateTournee(LocalDate dateTournee);

    List<Tournee> findByLivreurIdLivreur(Long idLivreur);

    List<Tournee> findByStatutTournee(StatutTournee statutTournee);

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM Tournee t
            WHERE t.livreur.idLivreur = :idLivreur
              AND t.dateTournee = :date
              AND t.statutTournee <> tn.fst.spring.livraisoncolis.entity.StatutTournee.ANNULEE
            """)
    boolean livreurOccupe(@Param("idLivreur") Long idLivreur, @Param("date") LocalDate date);

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM Tournee t
            WHERE t.livreur.idLivreur = :idLivreur
              AND t.dateTournee = :date
              AND t.idTournee <> :idTournee
              AND t.statutTournee <> tn.fst.spring.livraisoncolis.entity.StatutTournee.ANNULEE
            """)
    boolean livreurOccupeAutreTournee(
            @Param("idLivreur") Long idLivreur,
            @Param("date") LocalDate date,
            @Param("idTournee") Long idTournee
    );

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM Tournee t
            WHERE t.vehicule.idVehicule = :idVehicule
              AND t.dateTournee = :date
              AND t.statutTournee <> tn.fst.spring.livraisoncolis.entity.StatutTournee.ANNULEE
            """)
    boolean vehiculeOccupe(@Param("idVehicule") Long idVehicule, @Param("date") LocalDate date);

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM Tournee t
            WHERE t.vehicule.idVehicule = :idVehicule
              AND t.dateTournee = :date
              AND t.idTournee <> :idTournee
              AND t.statutTournee <> tn.fst.spring.livraisoncolis.entity.StatutTournee.ANNULEE
            """)
    boolean vehiculeOccupeAutreTournee(
            @Param("idVehicule") Long idVehicule,
            @Param("date") LocalDate date,
            @Param("idTournee") Long idTournee
    );
}
