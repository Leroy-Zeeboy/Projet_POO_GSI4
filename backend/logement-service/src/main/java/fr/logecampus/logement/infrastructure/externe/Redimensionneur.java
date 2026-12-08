package fr.logecampus.logement.infrastructure.externe;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

import javax.imageio.ImageIO;

/** Réduit une image en JPEG, sans l'agrandir (vignette et taille moyenne, EF-13). */
final class Redimensionneur {

    private Redimensionneur() {
    }

    /** Vide si le format n'est pas lisible par ImageIO (WebP) : l'originale reste alors servie. */
    static Optional<byte[]> reduire(byte[] image, int largeurMax) throws IOException {
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(image));
        if (source == null) {
            return Optional.empty();
        }
        double ratio = Math.min(1.0, (double) largeurMax / source.getWidth());
        int largeur = Math.max(1, (int) Math.round(source.getWidth() * ratio));
        int hauteur = Math.max(1, (int) Math.round(source.getHeight() * ratio));
        BufferedImage cible = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cible.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, largeur, hauteur, null);
        g.dispose();
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(cible, "jpg", sortie);
        return Optional.of(sortie.toByteArray());
    }
}
