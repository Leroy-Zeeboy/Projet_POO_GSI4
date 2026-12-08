package fr.logecampus.utilisateur.domaine.commun;

/** Dépendance externe indisponible ou non configurée (annuaire Keycloak) ; traduite en HTTP 503. */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
