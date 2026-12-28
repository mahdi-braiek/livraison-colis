package tn.fst.spring.livraisoncolis.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurApi> nonTrouve(RessourceIntrouvableException ex) {
        return repondre(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> accesRefuse(AccessDeniedException ex) {
        return repondre(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurApi> regleMetier(RegleMetierException ex) {
        return repondre(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> validationCorps(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .toList();
        String message = details.isEmpty()
                ? "Données de requête invalides."
                : "Données de requête invalides. " + String.join("; ", details);
        return repondre(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<ErreurApi> repondre(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErreurApi.de(status.value(), message));
    }
}
