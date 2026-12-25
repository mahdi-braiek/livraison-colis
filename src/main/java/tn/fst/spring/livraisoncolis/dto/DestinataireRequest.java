package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotBlank;

public record DestinataireRequest(
        @NotBlank(message = "Le nom est obligatoire.") String nomDest,
        @NotBlank(message = "Le prénom est obligatoire.") String prenomDest,
        String telephone,
        @NotBlank(message = "L'adresse est obligatoire.") String adresse,
        @NotBlank(message = "La ville est obligatoire.") String ville,
        @NotBlank(message = "Le code postal est obligatoire.") String codePostal
) {
}
