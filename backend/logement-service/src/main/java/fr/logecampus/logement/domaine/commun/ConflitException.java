package fr.logecampus.logement.domaine.commun;

/** Règle métier qui empêche l'action (dernière photo, maximum atteint…) ; traduite en HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
