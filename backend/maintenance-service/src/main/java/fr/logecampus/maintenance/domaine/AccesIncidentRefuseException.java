package fr.logecampus.maintenance.domaine;

/** L'utilisateur n'est ni le locataire auteur ni le bailleur concerné ; HTTP 403. */
public class AccesIncidentRefuseException extends RuntimeException {

    public AccesIncidentRefuseException(String message) {
        super(message);
    }
}
