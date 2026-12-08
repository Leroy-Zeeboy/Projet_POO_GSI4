package fr.logecampus.logement.infrastructure.externe;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

/** Redimensionnement automatique des photos (EF-13). */
class RedimensionneurTest {

    @Test
    void une_grande_image_est_reduite_en_gardant_ses_proportions() throws Exception {
        byte[] reduite = Redimensionneur.reduire(png(2000, 1000), 320).orElseThrow();

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(reduite));
        assertThat(image.getWidth()).isEqualTo(320);
        assertThat(image.getHeight()).isEqualTo(160);
    }

    @Test
    void une_petite_image_n_est_pas_agrandie_et_un_contenu_illisible_est_ignore() throws Exception {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(Redimensionneur.reduire(png(100, 50), 320).orElseThrow()));
        assertThat(image.getWidth()).isEqualTo(100);
        assertThat(Redimensionneur.reduire("RIFF....WEBP".getBytes(), 320)).isEmpty();
    }

    static byte[] png(int largeur, int hauteur) throws Exception {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB), "png", sortie);
        return sortie.toByteArray();
    }
}
