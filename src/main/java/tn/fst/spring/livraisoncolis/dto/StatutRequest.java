package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.fst.spring.livraisoncolis.entity.StatutColis;

public record StatutRequest(
        @NotNull(message = "Le nouveau statut est obligatoire.")
        StatutColis statut,

        @Size(max = 255, message = "Le lieu ne peut pas dépasser 255 caractères.")
        String lieu,

        @Size(max = 500, message = "Le commentaire ne peut pas dépasser 500 caractères.")
        String commentaire
) {
}
