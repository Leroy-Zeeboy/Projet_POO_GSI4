package fr.logecampus.cite.domaine;

/** Règle métier de la cité non respectée (traduite en HTTP 409). */
public class RegleCiteException extends RuntimeException {

    public RegleCiteException(String message) {
        super(message);
    }
}
