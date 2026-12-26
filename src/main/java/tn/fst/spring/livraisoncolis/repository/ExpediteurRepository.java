package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.entity.Expediteur;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpediteurRepository extends JpaRepository<Expediteur, Long> {

    Optional<Expediteur> findByEmail(String email);

    List<Expediteur> findByRaisonSocialeContainingIgnoreCase(String motif);

    List<Expediteur> findByVille(String ville);

    @Query("SELECT e FROM Expediteur e WHERE e.colis IS EMPTY")
    List<Expediteur> expediteursSansColis();
}
