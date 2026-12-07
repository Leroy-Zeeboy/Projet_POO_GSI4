package fr.logecampus.paiement.api;

import java.net.URI;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import fr.logecampus.paiement.application.AccesInterditException;
import fr.logecampus.paiement.application.ConflitException;
import fr.logecampus.paiement.application.IntrouvableException;
import fr.logecampus.paiement.application.SignatureInvalideException;
import fr.logecampus.paiement.domaine.BailleurNonValideException;
import fr.logecampus.paiement.domaine.LiquiditesInsuffisantesException;
import fr.logecampus.paiement.domaine.OperateurIndisponibleException;
import fr.logecampus.paiement.domaine.SoldeInsuffisantException;

/** Erreurs propres à paiement-service, au format ProblemDetail, en français (contrat openapi.yaml). */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursPaiement {

    @ExceptionHandler(IntrouvableException.class)
    ProblemDetail introuvable(IntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Introuvable", e.getMessage(), null);
    }

    @ExceptionHandler({AccesInterditException.class, BailleurNonValideException.class})
    ProblemDetail interdit(RuntimeException e) {
        return probleme(HttpStatus.FORBIDDEN, "Accès refusé", e.getMessage(), null);
    }

    @ExceptionHandler(ConflitException.class)
    ProblemDetail conflit(ConflitException e) {
        ProblemDetail pd = probleme(HttpStatus.CONFLICT, "Conflit", e.getMessage(), null);
        if (e.paiementId() != null) {
            pd.setProperty("paiementId", e.paiementId());
        }
        return pd;
    }

    @ExceptionHandler(SignatureInvalideException.class)
    ProblemDetail signature(SignatureInvalideException e) {
        return probleme(HttpStatus.UNAUTHORIZED, "Signature invalide", e.getMessage(), null);
    }

    @ExceptionHandler(SoldeInsuffisantException.class)
    ProblemDetail solde(SoldeInsuffisantException e) {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Solde insuffisant", e.getMessage(), "solde-insuffisant");
    }

    @ExceptionHandler(LiquiditesInsuffisantesException.class)
    ProblemDetail liquidites(LiquiditesInsuffisantesException e) {
        return probleme(HttpStatus.UNPROCESSABLE_ENTITY, "Liquidités insuffisantes", e.getMessage(),
                "liquidites-insuffisantes");
    }

    @ExceptionHandler(OperateurIndisponibleException.class)
    ProblemDetail operateur(OperateurIndisponibleException e) {
        return probleme(HttpStatus.BAD_GATEWAY, "Opérateur indisponible",
                e.getMessage() + " Aucun montant n'a été prélevé, vous pouvez réessayer.", null);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    ProblemDetail entete(MissingRequestHeaderException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide", "En-tête obligatoire absent : " + e.getHeaderName(), null);
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail, String type) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(statut, detail);
        pd.setTitle(titre);
        if (type != null) {
            pd.setType(URI.create("https://logecampus.cm/erreurs/" + type));
        }
        return pd;
    }
}
