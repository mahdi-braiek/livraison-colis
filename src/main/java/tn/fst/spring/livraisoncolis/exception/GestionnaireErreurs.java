package tn.fst.spring.livraisoncolis.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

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
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return construireReponseValidation(
                HttpStatus.BAD_REQUEST,
                "Données de requête invalides.",
                request,
                details
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurApi> gererValidationParametres(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> details = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                details.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage())
        );
        return construireReponseValidation(
                HttpStatus.BAD_REQUEST,
                "Paramètres de requête invalides.",
                request,
                details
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
        ErreurApi corps = ErreurApi.de(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(corps);
    }

    private ResponseEntity<ErreurApi> construireReponseValidation(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> details
    ) {
        ErreurApi corps = ErreurApi.deValidation(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                details
        );
        return ResponseEntity.status(status).body(corps);
    }
}
