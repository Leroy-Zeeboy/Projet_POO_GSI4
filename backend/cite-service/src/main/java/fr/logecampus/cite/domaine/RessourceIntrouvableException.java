package fr.logecampus.cite.domaine;

/** Session, candidature ou état des lieux inexistant (traduit en HTTP 404). */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
