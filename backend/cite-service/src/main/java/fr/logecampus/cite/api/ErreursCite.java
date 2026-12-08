package fr.logecampus.cite.api;

import java.net.URI;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.cite.domaine.RessourceIntrouvableException;

/** Erreurs propres à la cité, au format ProblemDetail (RFC 9457), en complément de GestionnaireErreurs. */
@RestControllerAdvice(basePackages = "fr.logecampus.cite")
class ErreursCite {

    @ExceptionHandler(RegleCiteException.class)
    ProblemDetail regle(RegleCiteException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        pd.setTitle("Règle de la cité non respectée");
        pd.setType(URI.create("https://logecampus.cm/erreurs/regle-cite"));
        return pd;
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        pd.setTitle("Introuvable");
        return pd;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflit(DataIntegrityViolationException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "L'opération entre en conflit avec une donnée existante (chambre déjà attribuée ou doublon).");
        pd.setTitle("Conflit");
        return pd;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail tropGros(MaxUploadSizeExceededException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.PAYLOAD_TOO_LARGE, "Le fichier est trop volumineux.");
        pd.setTitle("Fichier trop volumineux");
        return pd;
    }
}
