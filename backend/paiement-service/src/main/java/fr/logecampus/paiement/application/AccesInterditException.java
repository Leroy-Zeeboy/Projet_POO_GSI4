package fr.logecampus.paiement.application;

/** Ressource d'un autre utilisateur. */
public class AccesInterditException extends RuntimeException {
    public AccesInterditException(String message) {
        super(message);
    }
}
