package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.entity.Vehicule;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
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
        return TourneeResponse.depuis(tourneeRepository.save(tournee));
    }

    @Override
    public TourneeResponse modifyTournee(Long id, TourneeRequest request) {
        Tournee tournee = renseigner(trouverTournee(id), request);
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
}
