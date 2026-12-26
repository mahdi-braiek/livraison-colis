package tn.fst.spring.livraisoncolis.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExpediteurRequest(
        @NotBlank String raisonSociale,
        @NotBlank @Email String email,
        @Size(max = 20) String telephone,
        String adresse,
        String ville
) {
}
