package fr.logecampus.maintenance.domaine;

/** bail-service ne répond pas ; HTTP 503. */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
