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
import tn.fst.spring.livraisoncolis.enums.StatutColis;
import tn.fst.spring.livraisoncolis.enums.StatutTournee;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.LivreurRepository;
import tn.fst.spring.livraisoncolis.repository.TourneeRepository;
import tn.fst.spring.livraisoncolis.repository.VehiculeRepository;

import java.util.List;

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
        return tourneeRepository.findAll().stream().map(TourneeResponse::depuis).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TourneeResponse retrieveTournee(Long id) {
        return TourneeResponse.depuis(trouverTournee(id));
    }

    @Override
    public TourneeResponse addTournee(TourneeRequest request) {
        Tournee tournee = renseigner(new Tournee(), request);
        verifierDisponibilitePourCreation(tournee);
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse modifyTournee(Long id, TourneeRequest request) {
        Tournee tournee = renseigner(trouverTournee(id), request);
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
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

        tournee.ajouterColis(colis);
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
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
        tournee.setStatutTournee(StatutTournee.EN_COURS);
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse terminer(Long idTournee) {
        Tournee tournee = trouverTournee(idTournee);
        if (tournee.getStatutTournee() != StatutTournee.EN_COURS) {
            throw new RegleMetierException("Seule une tournée en cours peut être terminée.");
        }
        tournee.getColis().stream()
                .filter(colis -> colis.getStatut() == StatutColis.EN_COURS_DE_LIVRAISON)
                .forEach(colis -> colis.changerStatut(
                        StatutColis.ECHEC_LIVRAISON,
                        null,
                        "Échec de livraison à la clôture de la tournée"
                ));
        tournee.setStatutTournee(StatutTournee.TERMINEE);
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
    }

    @Override
    public void removeTournee(Long id) {
        Tournee tournee = trouverTournee(id);
        if (!tournee.getColis().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer une tournée qui contient des colis.");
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
        Livreur livreur = livreurRepository.findById(request.livreurId())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Livreur introuvable avec l'identifiant " + request.livreurId()
                ));
        Vehicule vehicule = vehiculeRepository.findById(request.vehiculeId())
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Véhicule introuvable avec l'identifiant " + request.vehiculeId()
                ));
        tournee.setDateTournee(request.dateTournee());
        tournee.setZone(request.zone());
        tournee.setStatutTournee(request.statutTournee());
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
}
