package fr.logecampus.utilisateur.domaine.otp;

/** Code expiré, déjà utilisé ou essais épuisés ; traduit en HTTP 410. */
public class OtpExpireException extends RuntimeException {

    public OtpExpireException(String message) {
        super(message);
    }
}
