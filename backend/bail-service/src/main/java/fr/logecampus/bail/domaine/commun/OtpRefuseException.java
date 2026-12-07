package fr.logecampus.bail.domaine.commun;

/** Code de signature faux, expiré ou épuisé (vérifié par utilisateur-service) ; traduit en HTTP 422. */
public class OtpRefuseException extends RuntimeException {

    public OtpRefuseException(String message) {
        super(message);
    }
}
