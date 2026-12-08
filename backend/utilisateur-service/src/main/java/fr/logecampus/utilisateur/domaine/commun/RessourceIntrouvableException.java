package fr.logecampus.utilisateur.domaine.commun;

/** Ressource absente ou invisible pour l'utilisateur ; traduite en HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
