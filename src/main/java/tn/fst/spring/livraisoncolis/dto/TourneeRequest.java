package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDate;

public record TourneeRequest(
        @NotNull(message = "La date de tournée est obligatoire.")
        @FutureOrPresent(message = "La date de tournée ne peut pas être dans le passé.")
        LocalDate dateTournee,
        @NotBlank(message = "La zone est obligatoire.") String zone,
        @NotNull(message = "Le livreur est obligatoire.") Long idLivreur,
        @NotNull(message = "Le véhicule est obligatoire.") Long idVehicule
) {
}
