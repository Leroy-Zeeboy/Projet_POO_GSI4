package fr.logecampus.maintenance.domaine;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Photo d'incident. Le type est déduit des premiers octets (type réel), jamais du nom
 * ni de l'en-tête envoyé par le client (AGENTS.md, section 10).
 */
public record Photo(byte[] contenu, String typeMime) {

    public Photo {
        Objects.requireNonNull(contenu, "contenu");
        Objects.requireNonNull(typeMime, "typeMime");
    }

    /** Contrôle le type réel (JPEG, PNG, WebP) et la taille maximale. */
    public static Photo verifier(byte[] contenu, long tailleMaxOctets) {
        if (contenu == null || contenu.length == 0) {
            throw new PhotoInvalideException("La photo est vide.");
        }
        if (contenu.length > tailleMaxOctets) {
            throw new PhotoInvalideException("La photo dépasse la taille maximale de "
                    + (tailleMaxOctets / (1024 * 1024)) + " Mo.");
        }
        return typeReel(contenu)
                .map(type -> new Photo(contenu, type))
                .orElseThrow(() -> new PhotoInvalideException("Seules les images JPEG, PNG ou WebP sont acceptées."));
    }

    static Optional<String> typeReel(byte[] o) {
        if (o.length >= 3 && (o[0] & 0xFF) == 0xFF && (o[1] & 0xFF) == 0xD8 && (o[2] & 0xFF) == 0xFF) {
            return Optional.of("image/jpeg");
        }
        if (o.length >= 8 && (o[0] & 0xFF) == 0x89 && o[1] == 'P' && o[2] == 'N' && o[3] == 'G'
                && o[4] == 0x0D && o[5] == 0x0A && o[6] == 0x1A && o[7] == 0x0A) {
            return Optional.of("image/png");
        }
        if (o.length >= 12 && o[0] == 'R' && o[1] == 'I' && o[2] == 'F' && o[3] == 'F'
                && o[8] == 'W' && o[9] == 'E' && o[10] == 'B' && o[11] == 'P') {
            return Optional.of("image/webp");
        }
        return Optional.empty();
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Photo p && Arrays.equals(contenu, p.contenu) && typeMime.equals(p.typeMime);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(contenu) + typeMime.hashCode();
    }

    @Override
    public String toString() {
        return "Photo[" + typeMime + ", " + contenu.length + " octets]";
    }
}
