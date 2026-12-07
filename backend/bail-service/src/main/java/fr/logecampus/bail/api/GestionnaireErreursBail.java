package fr.logecampus.bail.api;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.logecampus.bail.domaine.commun.AccesRefuseException;
import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.commun.FichierRefuseException;
import fr.logecampus.bail.domaine.commun.OtpRefuseException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.commun.ServiceIndisponibleException;

/** Erreurs propres au service, au format ProblemDetail (RFC 9457), en complément de GestionnaireErreurs. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class GestionnaireErreursBail {

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Introuvable", e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    ProblemDetail conflit(ConflitException e) {
        return probleme(HttpStatus.CONFLICT, "Conflit", e.getMessage());
    }

    @ExceptionHandler(FichierRefuseException.class)
    ProblemDetail fichierRefuse(FichierRefuseException e) {
        return probleme(e.isTropLourd() ? HttpStatus.PAYLOAD_TOO_LARGE : HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Fichier refusé", e.getMessage());
    }

    @ExceptionHandler(AccesRefuseException.class)
    ProblemDetail accesRefuse(AccesRefuseException e) {
        return probleme(HttpStatus.FORBIDDEN, "Accès refusé", e.getMessage());
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    ProblemDetail indisponible(ServiceIndisponibleException e) {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible", e.getMessage());
    }

    @ExceptionHandler(OtpRefuseException.class)
    ProblemDetail otpRefuse(OtpRefuseException e) {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Code refusé", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail donneesInvalides(IllegalArgumentException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Données invalides", e.getMessage());
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        return pd;
    }
}
