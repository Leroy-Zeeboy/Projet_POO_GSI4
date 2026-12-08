package fr.logecampus.bail.domaine.commun;

/** Règle métier qui empêche l'action (logement déjà réservé ou loué…) ; traduite en HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
