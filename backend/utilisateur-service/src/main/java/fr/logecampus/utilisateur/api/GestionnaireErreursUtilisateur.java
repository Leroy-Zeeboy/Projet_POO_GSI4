package fr.logecampus.utilisateur.api;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.commun.FichierRefuseException;
import fr.logecampus.utilisateur.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.utilisateur.domaine.commun.ServiceIndisponibleException;
import fr.logecampus.utilisateur.domaine.otp.OtpExpireException;
import fr.logecampus.utilisateur.domaine.otp.OtpIncorrectException;

/** Erreurs propres au service, au format ProblemDetail (RFC 9457), en complément de GestionnaireErreurs. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class GestionnaireErreursUtilisateur {

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Introuvable", e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    ProblemDetail conflit(ConflitException e) {
        return probleme(HttpStatus.CONFLICT, "Conflit", e.getMessage());
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    ProblemDetail indisponible(ServiceIndisponibleException e) {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible", e.getMessage());
    }

    @ExceptionHandler(FichierRefuseException.class)
    ProblemDetail fichierRefuse(FichierRefuseException e) {
        return probleme(e.isTropLourd() ? HttpStatus.PAYLOAD_TOO_LARGE : HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Fichier refusé", e.getMessage());
    }

    @ExceptionHandler(OtpExpireException.class)
    ProblemDetail otpExpire(OtpExpireException e) {
        return probleme(HttpStatus.GONE, "Code expiré", e.getMessage());
    }

    @ExceptionHandler(OtpIncorrectException.class)
    ProblemDetail otpIncorrect(OtpIncorrectException e) {
        ProblemDetail pd = probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Code incorrect", e.getMessage());
        pd.setProperty("essaisRestants", e.essaisRestants());
        return pd;
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        return pd;
    }
}
