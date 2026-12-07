package fr.logecampus.utilisateur.domaine.commun;

import java.util.Optional;

/** Type réel d'un fichier, lu dans ses premiers octets (jamais dans l'extension ni l'en-tête client). */
public enum TypeFichier {
    JPEG("image/jpeg"),
    PNG("image/png"),
    WEBP("image/webp"),
    PDF("application/pdf");

    private final String typeMime;

    TypeFichier(String typeMime) {
        this.typeMime = typeMime;
    }

    public String typeMime() {
        return typeMime;
    }

    public static Optional<TypeFichier> detecter(byte[] contenu) {
        if (commencePar(contenu, 0xFF, 0xD8, 0xFF)) {
            return Optional.of(JPEG);
        }
        if (commencePar(contenu, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return Optional.of(PNG);
        }
        if (commencePar(contenu, 0x25, 0x50, 0x44, 0x46, 0x2D)) {
            return Optional.of(PDF);
        }
        if (contenu.length >= 12 && commencePar(contenu, 0x52, 0x49, 0x46, 0x46)
                && contenu[8] == 'W' && contenu[9] == 'E' && contenu[10] == 'B' && contenu[11] == 'P') {
            return Optional.of(WEBP);
        }
        return Optional.empty();
    }

    private static boolean commencePar(byte[] contenu, int... signature) {
        if (contenu.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((contenu[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
