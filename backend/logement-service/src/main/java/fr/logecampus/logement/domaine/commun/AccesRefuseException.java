package fr.logecampus.logement.domaine.commun;

/** Action réservée à un autre utilisateur (propriétaire) ou à un bailleur validé ; traduite en HTTP 403. */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
