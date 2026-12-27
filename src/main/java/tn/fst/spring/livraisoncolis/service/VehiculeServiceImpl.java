package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.spring.livraisoncolis.dto.VehiculeRequest;
import tn.fst.spring.livraisoncolis.dto.VehiculeResponse;
import tn.fst.spring.livraisoncolis.entity.Vehicule;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.VehiculeRepository;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> retrieveAllVehicules() {
        return vehiculeRepository.findAll().stream().map(VehiculeResponse::depuis).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse retrieveVehicule(Long id) {
        return VehiculeResponse.depuis(trouverVehicule(id));
    }

    @Override
    public VehiculeResponse addVehicule(VehiculeRequest request) {
        verifierImmatriculationUnique(request.immatriculation(), null);
        return VehiculeResponse.depuis(vehiculeRepository.save(renseigner(new Vehicule(), request)));
    }

    @Override
    public VehiculeResponse modifyVehicule(Long id, VehiculeRequest request) {
        Vehicule vehicule = trouverVehicule(id);
        verifierImmatriculationUnique(request.immatriculation(), id);
        return VehiculeResponse.depuis(vehiculeRepository.save(renseigner(vehicule, request)));
    }

    @Override
    public void removeVehicule(Long id) {
        Vehicule vehicule = trouverVehicule(id);
        if (!vehicule.getTournees().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer un véhicule affecté à des tournées.");
        }
        vehiculeRepository.delete(vehicule);
        log.info("Véhicule supprimé : {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> vehiculesDisponibles(double capaciteMinimale) {
        return vehiculeRepository.findByDisponibleTrueAndCapaciteKgGreaterThanEqual(capaciteMinimale)
                .stream().map(VehiculeResponse::depuis).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse retrieveVehiculeByImmatriculation(String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Véhicule introuvable avec l'immatriculation " + immatriculation
                ));
        return VehiculeResponse.depuis(vehicule);
    }

    private Vehicule trouverVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Véhicule introuvable avec l'identifiant " + id
                ));
    }

    private void verifierImmatriculationUnique(String immatriculation, Long idCourant) {
        vehiculeRepository.findByImmatriculation(immatriculation)
                .filter(existant -> !existant.getIdVehicule().equals(idCourant))
                .ifPresent(existant -> {
                    throw new RegleMetierException("Un véhicule utilise déjà cette immatriculation.");
                });
    }

    private Vehicule renseigner(Vehicule vehicule, VehiculeRequest request) {
        vehicule.setImmatriculation(request.immatriculation());
        vehicule.setMarque(request.marque());
        vehicule.setModele(request.modele());
        vehicule.setTypeVehicule(request.typeVehicule());
        vehicule.setCapaciteKg(request.capaciteKg());
        vehicule.setDisponible(request.disponible());
        return vehicule;
    }
}
