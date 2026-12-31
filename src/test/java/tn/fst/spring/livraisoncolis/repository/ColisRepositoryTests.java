package tn.fst.spring.livraisoncolis.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Destinataire;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.entity.StatutColis;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ColisRepositoryTests {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ColisRepository colisRepository;

    @Test
    void trouveLesColisNonAffectesEtParExpediteur() {
        Expediteur expediteur = newExpediteur();
        Destinataire destinataire = newDestinataire();
        entityManager.persist(expediteur);
        entityManager.persist(destinataire);
        Colis colis = newColis("COL-2026-100001", expediteur, destinataire);
        entityManager.persist(colis);
        entityManager.flush();

        assertEquals(1, colisRepository.findByTourneeIsNull().size());
        assertTrue(colisRepository.findByTourneeIsNull().contains(colis));
        assertEquals(
                1,
                colisRepository.findByExpediteurIdExpediteur(expediteur.getIdExpediteur()).size()
        );
    }

    @Test
    void rechercheFonctionneSansCritereEtAvecLeStatutSeul() {
        Expediteur expediteur = newExpediteur();
        Destinataire destinataire = newDestinataire();
        entityManager.persist(expediteur);
        entityManager.persist(destinataire);
        entityManager.persist(newColis("COL-2026-100002", expediteur, destinataire));
        Colis livre = newColis("COL-2026-100003", expediteur, destinataire);
        livre.setStatut(StatutColis.PRIS_EN_CHARGE);
        livre.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
        livre.setStatut(StatutColis.LIVRE);
        entityManager.persist(livre);
        entityManager.flush();

        Page<Colis> sansCriteres = colisRepository.rechercher(
                null, null, null, null, null, null, null, PageRequest.of(0, 10)
        );
        Page<Colis> enregistres = colisRepository.rechercher(
                null, StatutColis.ENREGISTRE, null, null, null, null, null, PageRequest.of(0, 10)
        );

        assertEquals(2, sansCriteres.getTotalElements());
        assertEquals(1, enregistres.getTotalElements());
        assertEquals(StatutColis.ENREGISTRE, enregistres.getContent().get(0).getStatut());
    }

    private Expediteur newExpediteur() {
        Expediteur expediteur = new Expediteur();
        expediteur.setRaisonSociale("Expéditeur test");
        expediteur.setEmail("repository-test@example.test");
        expediteur.setDateInscription(LocalDate.now());
        return expediteur;
    }

    private Destinataire newDestinataire() {
        Destinataire destinataire = new Destinataire();
        destinataire.setNomDest("Ben Salem");
        destinataire.setPrenomDest("Amine");
        destinataire.setAdresse("Adresse test");
        destinataire.setVille("Tunis");
        destinataire.setCodePostal("1000");
        return destinataire;
    }

    private Colis newColis(String reference, Expediteur expediteur, Destinataire destinataire) {
        Colis colis = new Colis();
        colis.setReferenceColis(reference);
        colis.setDescription("Colis repository test");
        colis.setPoids(2.5);
        colis.setFragile(false);
        colis.setMontant(new BigDecimal("8.75"));
        colis.setDateCreation(LocalDateTime.now());
        colis.setDateLivraisonPrevue(LocalDate.now().plusDays(2));
        colis.setStatut(StatutColis.ENREGISTRE);
        colis.setExpediteur(expediteur);
        colis.setDestinataire(destinataire);
        return colis;
    }
}
