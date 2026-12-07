package fr.logecampus.utilisateur.domaine.commun;

/** Fichier refusé : trop lourd (413) ou d'un type non accepté (415). */
public class FichierRefuseException extends RuntimeException {

    private final boolean tropLourd;

    private FichierRefuseException(String message, boolean tropLourd) {
        super(message);
        this.tropLourd = tropLourd;
    }

    public static FichierRefuseException tropLourd(long tailleMax) {
        return new FichierRefuseException("Le fichier dépasse la taille maximale de " + tailleMax / (1024 * 1024) + " Mo.", true);
    }

    public static FichierRefuseException typeRefuse() {
        return new FichierRefuseException("Seules les images (JPEG, PNG, WebP) et les PDF sont acceptés.", false);
    }

    public boolean isTropLourd() {
        return tropLourd;
    }
}
