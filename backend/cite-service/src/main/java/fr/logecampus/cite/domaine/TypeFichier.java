package fr.logecampus.cite.domaine;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/** Type réel d'un fichier, lu dans ses premiers octets et non dans son nom ou son en-tête HTTP. */
public enum TypeFichier {
    JPEG("image/jpeg", true),
    PNG("image/png", true),
    WEBP("image/webp", true),
    PDF("application/pdf", false);

    private final String typeMime;
    private final boolean image;

    TypeFichier(String typeMime, boolean image) {
        this.typeMime = typeMime;
        this.image = image;
    }

    public String typeMime() {
        return typeMime;
    }

    public boolean estImage() {
        return image;
    }

    public static Optional<TypeFichier> detecter(byte[] contenu) {
        if (commencePar(contenu, 0xFF, 0xD8, 0xFF)) {
            return Optional.of(JPEG);
        }
        if (commencePar(contenu, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return Optional.of(PNG);
        }
        if (contenu.length >= 12 && ascii(contenu, 0, 4).equals("RIFF") && ascii(contenu, 8, 12).equals("WEBP")) {
            return Optional.of(WEBP);
        }
        if (contenu.length >= 5 && ascii(contenu, 0, 5).equals("%PDF-")) {
            return Optional.of(PDF);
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

    private static String ascii(byte[] contenu, int debut, int fin) {
        return new String(Arrays.copyOfRange(contenu, debut, fin), StandardCharsets.US_ASCII);
    }
}
