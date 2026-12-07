package fr.logecampus.utilisateur.domaine.otp;

/** Code faux ou ne correspondant pas à l'objet ; traduit en HTTP 422 avec les essais restants. */
public class OtpIncorrectException extends RuntimeException {

    private final int essaisRestants;

    public OtpIncorrectException(String message, int essaisRestants) {
        super(message);
        this.essaisRestants = essaisRestants;
    }

    public int essaisRestants() {
        return essaisRestants;
    }
}
