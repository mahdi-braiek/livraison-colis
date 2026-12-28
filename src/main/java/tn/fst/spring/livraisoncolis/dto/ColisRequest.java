package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ColisRequest(
        @Size(max = 255, message = "La description ne peut pas dépasser 255 caractères.")
        String description,

        @NotNull(message = "Le poids du colis est obligatoire.")
        @Positive(message = "Le poids du colis doit être strictement positif.")
        Double poids,

        boolean fragile,

        @NotNull(message = "La date de livraison prévue est obligatoire.")
        @FutureOrPresent(message = "La date de livraison prévue ne peut pas être dans le passé.")
        LocalDate dateLivraisonPrevue,

        @NotNull(message = "L'identifiant de l'expéditeur est obligatoire.")
        Long idExpediteur,

        @NotNull(message = "L'identifiant du destinataire est obligatoire.")
        Long idDestinataire
) {
}
