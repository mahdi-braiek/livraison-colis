package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.fst.spring.livraisoncolis.entity.TypeVehicule;

public record VehiculeRequest(
        @NotBlank(message = "L'immatriculation est obligatoire.") String immatriculation,
        String marque,
        String modele,
        @NotNull(message = "Le type de véhicule est obligatoire.") TypeVehicule typeVehicule,
        @Positive(message = "La capacité doit être positive.") double capaciteKg,
        @NotNull(message = "La disponibilité est obligatoire.") Boolean disponible
) {
}
