package tn.fst.spring.livraisoncolis.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurApi> gererRessourceIntrouvable(
            RessourceIntrouvableException ex,
            HttpServletRequest request
    ) {
        return construireReponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> gererAccesRefuse(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        return construireReponse(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurApi> gererRegleMetier(
            RegleMetierException ex,
            HttpServletRequest request
    ) {
        return construireReponse(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> gererConflitIntegrite(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        return construireReponse(
                HttpStatus.CONFLICT,
                "Conflit d'unicité ou contrainte de base de données violée.",
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> gererValidationCorps(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .toList();
        return construireReponse(
                HttpStatus.BAD_REQUEST,
                messageAvecDetails("Données de requête invalides.", details),
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurApi> gererValidationParametres(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + " : " + violation.getMessage())
                .toList();
        return construireReponse(
                HttpStatus.BAD_REQUEST,
                messageAvecDetails("Paramètres de requête invalides.", details),
                request
        );
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErreurApi> gererRequeteIllisible(
            Exception ex,
            HttpServletRequest request
    ) {
        return construireReponse(
                HttpStatus.BAD_REQUEST,
                "Format de requête ou valeur invalide.",
                request
        );
    }

    private ResponseEntity<ErreurApi> construireReponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(status).body(ErreurApi.de(status.value(), message));
    }

    private String messageAvecDetails(String message, List<String> details) {
        return details.isEmpty() ? message : message + " " + String.join("; ", details);
    }
}
