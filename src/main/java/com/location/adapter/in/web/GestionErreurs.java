package com.location.adapter.in.web;

import com.location.domain.exception.DomaineException;
import com.location.domain.exception.IntrouvableException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Traduit les exceptions en réponses HTTP au format standard ProblemDetail (RFC 9457).
 * Hérite de ResponseEntityExceptionHandler pour les erreurs Spring MVC (JSON illisible, etc.).
 */
@RestControllerAdvice
public class GestionErreurs extends ResponseEntityExceptionHandler {

    @ExceptionHandler(IntrouvableException.class)
    public ProblemDetail introuvable(IntrouvableException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        probleme.setTitle("Ressource introuvable");
        return probleme;
    }

    @ExceptionHandler(DomaineException.class)
    public ProblemDetail regleMetier(DomaineException exception) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        probleme.setTitle("Règle métier non respectée");
        return probleme;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> erreurs = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField,
                        erreur -> String.valueOf(erreur.getDefaultMessage()),
                        (premier, second) -> premier));
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requête invalide");
        probleme.setTitle("Données invalides");
        probleme.setProperty("erreurs", erreurs);
        return ResponseEntity.badRequest().body(probleme);
    }
}
