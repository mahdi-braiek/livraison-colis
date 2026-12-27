package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.VehiculeRequest;
import tn.fst.spring.livraisoncolis.dto.VehiculeResponse;

import java.util.List;

public interface IVehiculeService {

    List<VehiculeResponse> retrieveAllVehicules();

    VehiculeResponse retrieveVehicule(Long id);

    VehiculeResponse addVehicule(VehiculeRequest request);

    VehiculeResponse modifyVehicule(Long id, VehiculeRequest request);

    void removeVehicule(Long id);

    List<VehiculeResponse> vehiculesDisponibles(double capaciteMinimale);

    VehiculeResponse retrieveVehiculeByImmatriculation(String immatriculation);
}
