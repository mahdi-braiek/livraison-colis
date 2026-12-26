package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LivreurRequest(
        @NotBlank(message = "Le nom est obligatoire.") String nomLiv,
        @NotBlank(message = "Le prénom est obligatoire.") String prenomLiv,
        @NotBlank(message = "Le CIN est obligatoire.")
        @Pattern(regexp = "\\d{8}", message = "Le CIN doit contenir 8 chiffres.") String cin,
        String telephone,
        @NotBlank(message = "Le numéro de permis est obligatoire.") String numeroPermis,
        @NotNull(message = "La disponibilité est obligatoire.") Boolean disponible
) {
}
