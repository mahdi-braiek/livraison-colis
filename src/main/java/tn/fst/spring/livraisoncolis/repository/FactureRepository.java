package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByExpediteurIdExpediteur(Long idExpediteur);

    List<Facture> findByEstPayeeFalse();

    boolean existsByNumeroFacture(String numeroFacture);

    boolean existsByExpediteurIdExpediteur(Long idExpediteur);

    @Query("SELECT SUM(f.montantTotal) FROM Facture f WHERE f.expediteur.idExpediteur = :idExpediteur AND f.estPayee = false")
    BigDecimal montantImpaye(@Param("idExpediteur") Long idExpediteur);
}
