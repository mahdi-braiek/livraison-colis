package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.entity.Vehicule;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.entity.StatutTournee;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.LivreurRepository;
import tn.fst.spring.livraisoncolis.repository.TourneeRepository;
import tn.fst.spring.livraisoncolis.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class TourneeServiceImpl implements ITourneeService {

    private final TourneeRepository tourneeRepository;
    private final LivreurRepository livreurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ColisRepository colisRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TourneeResponse> retrieveAllTournees() {
        return tourneeRepository.findAll().stream().map(TourneeResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TourneeResponse> retrieveTournees(LocalDate date) {
        List<Tournee> tournees = date == null
                ? tourneeRepository.findAll()
                : tourneeRepository.findByDateTournee(date);
        return tournees.stream().map(TourneeResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TourneeResponse retrieveTournee(Long id) {
        return TourneeResponse.from(trouverTournee(id));
    }

    @Override
    public TourneeResponse addTournee(TourneeRequest request) {
        Tournee tournee = renseigner(new Tournee(), request);
        tournee.setStatutTournee(StatutTournee.PLANIFIEE);
        verifierDisponibilitePourCreation(tournee);
        return TourneeResponse.from(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse modifyTournee(Long id, TourneeRequest request) {
        Tournee tournee = trouverTournee(id);
        if (tournee.getStatutTournee() != StatutTournee.PLANIFIEE) {
            throw new RegleMetierException("Seule une tournée planifiée peut être modifiée.");
        }

        Livreur livreur = livreurRepository.findById(request.idLivreur())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Livreur introuvable avec l'identifiant " + request.idLivreur()
                ));
        Vehicule vehicule = vehiculeRepository.findById(request.idVehicule())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Véhicule introuvable avec l'identifiant " + request.idVehicule()
                ));
        verifierDisponibilitePourModification(tournee, livreur, vehicule, request.dateTournee());

        boolean vehiculeModifie = !Objects.equals(
                tournee.getVehicule().getIdVehicule(),
                vehicule.getIdVehicule()
        );
        if (vehiculeModifie && tournee.chargeTotale() > vehicule.getCapaciteKg()) {
            throw new RegleMetierException("Capacité du véhicule dépassée");
        }

        tournee.setDateTournee(request.dateTournee());
        tournee.setZone(request.zone());
        livreur.ajouterTournee(tournee);
        vehicule.ajouterTournee(tournee);
        return TourneeResponse.from(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse affecterColis(Long idTournee, Long idColis) {
        Tournee tournee = trouverTournee(idTournee);
        Colis colis = colisRepository.findById(idColis)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Colis introuvable avec l'identifiant " + idColis
                ));
        if (tournee.getStatutTournee() != StatutTournee.PLANIFIEE) {
            throw new RegleMetierException("Un colis ne peut être affecté qu'à une tournée planifiée.");
        }
        if (colis.getStatut() != StatutColis.ENREGISTRE) {
            throw new RegleMetierException("Seul un colis enregistré peut être affecté à une tournée.");
        }
        if (colis.getTournee() != null) {
            throw new RegleMetierException("Le colis est déjà affecté à une tournée.");
        }
        verifierTransition(colis, StatutColis.PRIS_EN_CHARGE);
        if (tournee.chargeTotale() + colis.getPoids() > tournee.getVehicule().getCapaciteKg()) {
            throw new RegleMetierException("Capacité du véhicule dépassée");
        }

        tournee.ajouterColis(colis);
        colis.setTournee(tournee);
        colis.changerStatut(
                StatutColis.PRIS_EN_CHARGE,
                null,
                "Affecté à la tournée " + idTournee
        );
        return TourneeResponse.from(tourneeRepository.save(tournee));
    }

    @Override
    public void retirerColis(Long idTournee, Long idColis) {
        Tournee tournee = trouverTournee(idTournee);
        Colis colis = colisRepository.findById(idColis)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Colis introuvable avec l'identifiant " + idColis
                ));
        if (!tournee.getColis().contains(colis)) {
            throw new RegleMetierException("Le colis n'est pas affecté à cette tournée.");
        }
        tournee.getColis().remove(colis);
        colis.setTournee(null);
    }

    @Override
    public TourneeResponse demarrer(Long idTournee) {
        Tournee tournee = trouverTournee(idTournee);
        if (tournee.getStatutTournee() != StatutTournee.PLANIFIEE) {
            throw new RegleMetierException("Seule une tournée planifiée peut être démarrée.");
        }
        if (tournee.getColis().isEmpty()) {
            throw new RegleMetierException("Une tournée vide ne peut pas être démarrée.");
        }
        tournee.getColis().forEach(colis ->
                verifierTransition(colis, StatutColis.EN_COURS_DE_LIVRAISON)
        );
        tournee.getColis().forEach(colis -> colis.changerStatut(
                StatutColis.EN_COURS_DE_LIVRAISON,
                null,
                "Tournée démarrée"
        ));
        tournee.setStatutTournee(StatutTournee.EN_COURS);
        return TourneeResponse.from(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse terminer(Long idTournee) {
        Tournee tournee = trouverTournee(idTournee);
        if (tournee.getStatutTournee() != StatutTournee.EN_COURS) {
            throw new RegleMetierException("Seule une tournée en cours peut être terminée.");
        }
        tournee.getColis().stream()
                .filter(colis -> colis.getStatut() == StatutColis.EN_COURS_DE_LIVRAISON)
                .forEach(colis -> {
                    verifierTransition(colis, StatutColis.ECHEC_LIVRAISON);
                    colis.changerStatut(
                            StatutColis.ECHEC_LIVRAISON,
                            null,
                            "Échec de livraison à la clôture de la tournée"
                    );
                });
        tournee.setStatutTournee(StatutTournee.TERMINEE);
        return TourneeResponse.from(tourneeRepository.save(tournee));
    }

    @Override
    public void removeTournee(Long id) {
        Tournee tournee = trouverTournee(id);
        if (tournee.getStatutTournee() != StatutTournee.PLANIFIEE) {
            throw new RegleMetierException("Seule une tournée planifiée peut être supprimée.");
        }
        for (Colis colis : List.copyOf(tournee.getColis())) {
            colis.retirerDeTournee();
        }
        tourneeRepository.delete(tournee);
        log.info("Tournée supprimée : {}", id);
    }

    private Tournee trouverTournee(Long id) {
        return tourneeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Tournée introuvable avec l'identifiant " + id
                ));
    }

    private Tournee renseigner(Tournee tournee, TourneeRequest request) {
        Livreur livreur = livreurRepository.findById(request.idLivreur())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Livreur introuvable avec l'identifiant " + request.idLivreur()
                ));
        Vehicule vehicule = vehiculeRepository.findById(request.idVehicule())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Véhicule introuvable avec l'identifiant " + request.idVehicule()
                ));
        tournee.setDateTournee(request.dateTournee());
        tournee.setZone(request.zone());
        livreur.ajouterTournee(tournee);
        vehicule.ajouterTournee(tournee);
        return tournee;
    }

    private void verifierDisponibilitePourCreation(Tournee tournee) {
        if (tournee.getStatutTournee() != StatutTournee.PLANIFIEE) {
            throw new RegleMetierException("Une nouvelle tournée doit être planifiée.");
        }
        if (!tournee.getLivreur().isDisponible()
                || tourneeRepository.livreurOccupe(
                        tournee.getLivreur().getIdLivreur(), tournee.getDateTournee())) {
            throw new RegleMetierException("Le livreur n'est pas disponible à cette date.");
        }
        if (!tournee.getVehicule().isDisponible()
                || tourneeRepository.vehiculeOccupe(
                        tournee.getVehicule().getIdVehicule(), tournee.getDateTournee())) {
            throw new RegleMetierException("Le véhicule n'est pas disponible à cette date.");
        }
    }

    private void verifierDisponibilitePourModification(
            Tournee tournee,
            Livreur livreur,
            Vehicule vehicule,
            LocalDate date
    ) {
        if (!livreur.isDisponible()
                || tourneeRepository.livreurOccupeAutreTournee(
                        livreur.getIdLivreur(), date, tournee.getIdTournee())) {
            throw new RegleMetierException("Le livreur n'est pas disponible à cette date.");
        }
        if (!vehicule.isDisponible()
                || tourneeRepository.vehiculeOccupeAutreTournee(
                        vehicule.getIdVehicule(), date, tournee.getIdTournee())) {
            throw new RegleMetierException("Le véhicule n'est pas disponible à cette date.");
        }
    }

    private void verifierTransition(Colis colis, StatutColis cible) {
        if (colis.getStatut() == null || !colis.getStatut().peutPasserA(cible)) {
            throw new RegleMetierException(
                    "Transition de statut interdite : " + colis.getStatut() + " -> " + cible
            );
        }
    }
}
