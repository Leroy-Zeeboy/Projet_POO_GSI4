package fr.logecampus.commun.erreur;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.logecampus.commun.etat.TransitionInterditeException;

/** Erreurs au format ProblemDetail (RFC 9457), messages en français. */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(TransitionInterditeException.class)
    ProblemDetail transitionInterdite(TransitionInterditeException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        pd.setTitle("Transition interdite");
        pd.setType(URI.create("https://logecampus.cm/erreurs/transition-interdite"));
        pd.setProperty("etat", e.getEtat());
        pd.setProperty("action", e.getAction());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(f -> f.getField(), f -> String.valueOf(f.getDefaultMessage()), (a, b) -> a));
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Certains champs sont invalides.");
        pd.setTitle("Données invalides");
        pd.setProperty("champs", champs);
        return pd;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail argumentInvalide(IllegalArgumentException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        pd.setTitle("Requête invalide");
        return pd;
    }
}
