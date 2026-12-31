package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.Test;
import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.entity.StatutTournee;
import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.entity.Vehicule;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.LivreurRepository;
import tn.fst.spring.livraisoncolis.repository.TourneeRepository;
import tn.fst.spring.livraisoncolis.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TourneeServiceImplTests {

    private final TourneeRepository tourneeRepository = mock(TourneeRepository.class);
    private final LivreurRepository livreurRepository = mock(LivreurRepository.class);
    private final VehiculeRepository vehiculeRepository = mock(VehiculeRepository.class);
    private final ColisRepository colisRepository = mock(ColisRepository.class);
    private final TourneeServiceImpl service = new TourneeServiceImpl(
            tourneeRepository,
            livreurRepository,
            vehiculeRepository,
            colisRepository
    );

    @Test
    void affectationRefuseUnDepassementDeCapacite() {
        Tournee tournee = tournee(1L, StatutTournee.PLANIFIEE, 5);
        Colis existant = new Colis();
        existant.setPoids(4);
        tournee.ajouterColis(existant);
        Colis colis = new Colis();
        colis.setIdColis(2L);
        colis.setPoids(2);
        colis.setStatut(StatutColis.ENREGISTRE);
        when(tourneeRepository.findById(1L)).thenReturn(Optional.of(tournee));
        when(colisRepository.findById(2L)).thenReturn(Optional.of(colis));

        assertThrows(RegleMetierException.class, () -> service.affecterColis(1L, 2L));
    }

    @Test
    void creationRefuseUnLivreurOccupe() {
        LocalDate date = LocalDate.now().plusDays(1);
        Livreur livreur = livreur(10L);
        Vehicule vehicule = vehicule(20L, 100);
        when(livreurRepository.findById(10L)).thenReturn(Optional.of(livreur));
        when(vehiculeRepository.findById(20L)).thenReturn(Optional.of(vehicule));
        when(tourneeRepository.livreurOccupe(10L, date)).thenReturn(true);

        assertThrows(
                RegleMetierException.class,
                () -> service.addTournee(new TourneeRequest(date, "Tunis", 10L, 20L))
        );
    }

    @Test
    void affectationPasseLeColisAuStatutPrisEnCharge() {
        Tournee tournee = tournee(1L, StatutTournee.PLANIFIEE, 100);
        Colis colis = new Colis();
        colis.setIdColis(2L);
        colis.setPoids(2.5);
        colis.setStatut(StatutColis.ENREGISTRE);
        when(tourneeRepository.findById(1L)).thenReturn(Optional.of(tournee));
        when(colisRepository.findById(2L)).thenReturn(Optional.of(colis));
        when(tourneeRepository.save(any(Tournee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TourneeResponse response = service.affecterColis(1L, 2L);

        assertEquals(1L, response.idTournee());
        assertEquals(StatutColis.PRIS_EN_CHARGE, colis.getStatut());
        assertEquals(tournee, colis.getTournee());
        assertEquals(2, colis.getSuivis().size());
    }

    @Test
    void terminerPasseLesColisNonLivresEnEchecLivraison() {
        Tournee tournee = tournee(1L, StatutTournee.EN_COURS, 100);
        Colis colis = new Colis();
        colis.setPoids(2);
        colis.setStatut(StatutColis.ENREGISTRE);
        colis.setStatut(StatutColis.PRIS_EN_CHARGE);
        colis.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
        tournee.ajouterColis(colis);
        when(tourneeRepository.findById(1L)).thenReturn(Optional.of(tournee));
        when(tourneeRepository.save(any(Tournee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TourneeResponse response = service.terminer(1L);

        assertEquals(StatutTournee.TERMINEE, response.statutTournee());
        assertEquals(StatutColis.ECHEC_LIVRAISON, colis.getStatut());
        assertEquals(4, colis.getSuivis().size());
    }

    private Tournee tournee(Long id, StatutTournee statut, double capacite) {
        Tournee tournee = new Tournee();
        tournee.setIdTournee(id);
        tournee.setStatutTournee(statut);
        tournee.setLivreur(livreur(10L));
        tournee.setVehicule(vehicule(20L, capacite));
        return tournee;
    }

    private Livreur livreur(Long id) {
        Livreur livreur = new Livreur();
        livreur.setIdLivreur(id);
        livreur.setDisponible(true);
        return livreur;
    }

    private Vehicule vehicule(Long id, double capacite) {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(id);
        vehicule.setCapaciteKg(capacite);
        vehicule.setDisponible(true);
        return vehicule;
    }
}
