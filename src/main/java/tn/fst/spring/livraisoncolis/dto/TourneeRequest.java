package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.fst.spring.livraisoncolis.enums.StatutTournee;

import java.time.LocalDate;

public record TourneeRequest(
        @NotNull(message = "La date de tournée est obligatoire.") LocalDate dateTournee,
        @NotBlank(message = "La zone est obligatoire.") String zone,
        @NotNull(message = "Le statut de tournée est obligatoire.") StatutTournee statutTournee,
        @NotNull(message = "Le livreur est obligatoire.") Long livreurId,
        @NotNull(message = "Le véhicule est obligatoire.") Long vehiculeId
) {
}
