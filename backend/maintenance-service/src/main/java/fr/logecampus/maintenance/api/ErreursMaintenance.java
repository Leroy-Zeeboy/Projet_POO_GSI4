package fr.logecampus.maintenance.api;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import fr.logecampus.maintenance.domaine.AccesIncidentRefuseException;
import fr.logecampus.maintenance.domaine.AucunBailActifException;
import fr.logecampus.maintenance.domaine.IncidentIntrouvableException;
import fr.logecampus.maintenance.domaine.PhotoInvalideException;
import fr.logecampus.maintenance.domaine.ServiceIndisponibleException;
import jakarta.validation.ConstraintViolationException;

/** Erreurs propres à la maintenance, au format ProblemDetail (complète GestionnaireErreurs de commun). */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ErreursMaintenance {

    @ExceptionHandler(AucunBailActifException.class)
    ProblemDetail aucunBail(AucunBailActifException e) {
        return probleme(HttpStatus.FORBIDDEN, "Aucun bail actif", e.getMessage());
    }

    @ExceptionHandler(AccesIncidentRefuseException.class)
    ProblemDetail accesRefuse(AccesIncidentRefuseException e) {
        return probleme(HttpStatus.FORBIDDEN, "Accès refusé", e.getMessage());
    }

    @ExceptionHandler(IncidentIntrouvableException.class)
    ProblemDetail introuvable(IncidentIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Introuvable", e.getMessage());
    }

    @ExceptionHandler(PhotoInvalideException.class)
    ProblemDetail photoInvalide(PhotoInvalideException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Photo refusée", e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ProblemDetail photoTropLourde(MaxUploadSizeExceededException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Photo refusée", "La photo dépasse la taille maximale autorisée.");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail contrainte(ConstraintViolationException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Données invalides", e.getConstraintViolations().stream()
                .map(v -> v.getMessage()).findFirst().orElse("Certains champs sont invalides."));
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    ProblemDetail indisponible(ServiceIndisponibleException e) {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible", e.getMessage());
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        return pd;
    }
}
