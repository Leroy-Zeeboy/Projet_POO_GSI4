package fr.logecampus.utilisateur.domaine.commun;

/** Règle métier qui empêche l'action (compte déjà existant…) ; traduite en HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
