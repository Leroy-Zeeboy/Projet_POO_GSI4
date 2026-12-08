package fr.logecampus.paiement.application;

/** Ressource inconnue, ou appartenant à un autre utilisateur sans que son existence doive être révélée. */
public class IntrouvableException extends RuntimeException {
    public IntrouvableException(String message) {
        super(message);
    }
}
