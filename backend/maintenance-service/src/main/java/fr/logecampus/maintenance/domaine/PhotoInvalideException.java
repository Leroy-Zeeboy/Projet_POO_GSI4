package fr.logecampus.maintenance.domaine;

/** Photo refusée (type réel ou taille) ; HTTP 400. */
public class PhotoInvalideException extends RuntimeException {

    public PhotoInvalideException(String message) {
        super(message);
    }
}
