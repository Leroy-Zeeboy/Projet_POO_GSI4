package fr.logecampus.maintenance.domaine;

/** Incident inconnu ; HTTP 404. */
public class IncidentIntrouvableException extends RuntimeException {

    public IncidentIntrouvableException(String message) {
        super(message);
    }
}
