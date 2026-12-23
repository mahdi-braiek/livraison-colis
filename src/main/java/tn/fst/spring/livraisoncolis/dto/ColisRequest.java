package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ColisRequest(
        @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères.")
        String description,

        @Positive(message = "Le poids du colis doit être strictement positif.")
        double poids,

        boolean fragile,

        @NotNull(message = "La date de livraison prévue est obligatoire.")
        @FutureOrPresent(message = "La date de livraison prévue ne peut pas être dans le passé.")
        LocalDate dateLivraisonPrevue,

        @NotNull(message = "L'identifiant de l'expéditeur est obligatoire.")
        Long expediteurId,

        @NotNull(message = "L'identifiant du destinataire est obligatoire.")
        Long destinataireId
) {
}
