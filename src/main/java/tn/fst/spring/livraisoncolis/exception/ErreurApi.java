package tn.fst.spring.livraisoncolis.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErreurApi(
        LocalDateTime horodatage,
        int statut,
        String erreur,
        String message,
        String chemin,
        Map<String, String> details
) {
    public static ErreurApi de(int statut, String erreur, String message, String chemin) {
        return new ErreurApi(LocalDateTime.now(), statut, erreur, message, chemin, Map.of());
    }

    public static ErreurApi deValidation(
            int statut,
            String erreur,
            String message,
            String chemin,
            Map<String, String> details
    ) {
        return new ErreurApi(LocalDateTime.now(), statut, erreur, message, chemin, details);
    }
}
