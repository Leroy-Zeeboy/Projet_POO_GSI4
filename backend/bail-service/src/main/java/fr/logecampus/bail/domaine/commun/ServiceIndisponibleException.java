package fr.logecampus.bail.domaine.commun;

/** Un service appelé pour un contrôle immédiat ne répond pas ; traduite en HTTP 503. */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
