package fr.logecampus.maintenance.domaine;

/** Le demandeur n'a pas de bail actif (RG-13) ; HTTP 403. */
public class AucunBailActifException extends RuntimeException {

    public AucunBailActifException(String message) {
        super(message);
    }
}
