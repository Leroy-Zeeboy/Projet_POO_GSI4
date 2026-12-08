package fr.logecampus.logement.domaine.annonce;

/** Position GPS facultative du bien (EF-15). */
public record Position(double latitude, double longitude) {

    public Position {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Position GPS invalide.");
        }
    }
}
