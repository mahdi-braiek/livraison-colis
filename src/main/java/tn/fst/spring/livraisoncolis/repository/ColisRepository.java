package tn.fst.spring.livraisoncolis.repository;

import tn.fst.spring.livraisoncolis.dto.ChiffreAffaires;
import tn.fst.spring.livraisoncolis.dto.PerformanceLivreur;
import tn.fst.spring.livraisoncolis.dto.StatutCompte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.StatutColis;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ColisRepository extends JpaRepository<Colis, Long> {

    Optional<Colis> findByReferenceColis(String referenceColis);

    boolean existsByReferenceColis(String referenceColis);

    List<Colis> findByStatut(StatutColis statut);

    List<Colis> findByStatutIn(Collection<StatutColis> statuts);

    boolean existsByExpediteurIdExpediteur(Long idExpediteur);

    List<Colis> findByExpediteurIdExpediteur(Long idExpediteur);

    List<Colis> findByDestinataireVille(String ville);

    List<Colis> findByPoidsBetween(double poidsMin, double poidsMax);

    List<Colis> findByFragileTrue();

    Page<Colis> findByExpediteurEmailIgnoreCase(String email, Pageable pageable);

    Page<Colis> findByTourneeLivreurCinIgnoreCase(String cin, Pageable pageable);

    List<Colis> findByDestinataireIdDestinataire(Long idDestinataire);

    List<Colis> findByTourneeIdTournee(Long tourneeId);

    List<Colis> findByTourneeIsNull();

    List<Colis> findByDateLivraisonPrevueBeforeAndStatutNotIn(
            LocalDate date,
            Collection<StatutColis> statutsFinaux
    );

    List<Colis> findByDateLivraisonPrevueBeforeAndStatutIn(
            LocalDate date,
            Collection<StatutColis> statuts
    );

    @Query("""
            SELECT c FROM Colis c
            WHERE c.dateLivraisonPrevue < :date
              AND c.statut NOT IN :statutsFinaux
              AND LOWER(c.expediteur.email) = LOWER(:email)
            """)
    List<Colis> findByDateLivraisonPrevueBeforeAndStatutNotInAndExpediteurEmailIgnoreCase(
            @Param("date") LocalDate date,
            @Param("statutsFinaux") Collection<StatutColis> statutsFinaux,
            @Param("email") String email
    );

    long countByTourneeIdTournee(Long tourneeId);

    long countByStatut(StatutColis statut);

    @Query("""
            SELECT c FROM Colis c
            LEFT JOIN c.tournee t
            LEFT JOIN t.livreur l
            WHERE (:reference IS NULL OR LOWER(c.referenceColis) LIKE LOWER(CONCAT('%', :reference, '%')))
              AND (:statut IS NULL OR c.statut = :statut)
              AND (:idExpediteur IS NULL OR c.expediteur.idExpediteur = :idExpediteur)
              AND (:idDestinataire IS NULL OR c.destinataire.idDestinataire = :idDestinataire)
              AND (:fragile IS NULL OR c.fragile = :fragile)
              AND (:dateDebut IS NULL OR c.dateLivraisonPrevue >= :dateDebut)
              AND (:dateFin IS NULL OR c.dateLivraisonPrevue <= :dateFin)
              AND (:expediteurEmail IS NULL OR LOWER(c.expediteur.email) = LOWER(:expediteurEmail))
              AND (:livreurCin IS NULL OR LOWER(l.cin) = LOWER(:livreurCin))
            """)
    Page<Colis> rechercherAvecPerimetre(
            @Param("reference") String reference,
            @Param("statut") StatutColis statut,
            @Param("idExpediteur") Long idExpediteur,
            @Param("idDestinataire") Long idDestinataire,
            @Param("fragile") Boolean fragile,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("expediteurEmail") String expediteurEmail,
            @Param("livreurCin") String livreurCin,
            Pageable pageable
    );

    default Page<Colis> rechercher(
            String reference,
            StatutColis statut,
            Long idExpediteur,
            Long idDestinataire,
            Boolean fragile,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable
    ) {
        return rechercherAvecPerimetre(
                reference,
                statut,
                idExpediteur,
                idDestinataire,
                fragile,
                dateDebut,
                dateFin,
                null,
                null,
                pageable
        );
    }

    @Query("SELECT COALESCE(SUM(c.poids), 0.0) FROM Colis c WHERE c.tournee.idTournee = :tourneeId")
    double sommePoidsParTournee(@Param("tourneeId") Long tourneeId);

    @Query("""
            SELECT c FROM Colis c
            WHERE c.expediteur.idExpediteur = :expediteurId
              AND c.statut = tn.fst.spring.livraisoncolis.entity.StatutColis.LIVRE
              AND c.facture IS NULL
            """)
    List<Colis> colisAFacturer(@Param("expediteurId") Long expediteurId);

    @Query("""
            SELECT c FROM Colis c
            WHERE c.expediteur.idExpediteur = :idExpediteur
              AND c.statut = :statut
              AND c.dateCreation >= :debut
              AND c.dateCreation < :fin
              AND c.facture IS NULL
            """)
    List<Colis> colisAFacturerParPeriode(
            @Param("idExpediteur") Long idExpediteur,
            @Param("statut") StatutColis statut,
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
            SELECT new tn.fst.spring.livraisoncolis.dto.StatutCompte(c.statut, COUNT(c))
            FROM Colis c GROUP BY c.statut
            """)
    List<StatutCompte> compterParStatut();

    @Query("""
            SELECT new tn.fst.spring.livraisoncolis.dto.ChiffreAffaires(e.idExpediteur, e.raisonSociale, SUM(c.montant))
            FROM Colis c JOIN c.expediteur e
            WHERE c.statut = tn.fst.spring.livraisoncolis.entity.StatutColis.LIVRE
            GROUP BY e.idExpediteur, e.raisonSociale
            ORDER BY SUM(c.montant) DESC
            """)
    List<ChiffreAffaires> chiffreAffairesParExpediteur();

    @Query("""
            SELECT new tn.fst.spring.livraisoncolis.dto.PerformanceLivreur(l.idLivreur, l.nomLiv, l.prenomLiv, COUNT(c))
            FROM Colis c JOIN c.tournee t JOIN t.livreur l
            WHERE c.statut = tn.fst.spring.livraisoncolis.entity.StatutColis.LIVRE
            GROUP BY l.idLivreur, l.nomLiv, l.prenomLiv
            ORDER BY COUNT(c) DESC
            """)
    List<PerformanceLivreur> livraisonsParLivreur();
}
