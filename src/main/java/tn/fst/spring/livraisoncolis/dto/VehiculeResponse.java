package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Vehicule;
import tn.fst.spring.livraisoncolis.entity.TypeVehicule;

public record VehiculeResponse(
        Long idVehicule,
        String immatriculation,
        String marque,
        String modele,
        TypeVehicule typeVehicule,
        double capaciteKg,
        boolean disponible
) {

    public static VehiculeResponse from(Vehicule vehicule) {
        return new VehiculeResponse(
                vehicule.getIdVehicule(),
                vehicule.getImmatriculation(),
                vehicule.getMarque(),
                vehicule.getModele(),
                vehicule.getTypeVehicule(),
                vehicule.getCapaciteKg(),
                vehicule.isDisponible()
        );
    }
}
