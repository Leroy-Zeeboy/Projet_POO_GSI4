package fr.logecampus.maintenance.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

/** Photo facultative : type réel vérifié (JPEG, PNG, WebP) et taille maximale (AGENTS.md, section 10). */
class PhotoTest {

    static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10};
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0};
    static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};

    @Test
    void reconnait_le_type_reel() {
        assertThat(Photo.verifier(JPEG, 100).typeMime()).isEqualTo("image/jpeg");
        assertThat(Photo.verifier(PNG, 100).typeMime()).isEqualTo("image/png");
        assertThat(Photo.verifier(WEBP, 100).typeMime()).isEqualTo("image/webp");
    }

    @Test
    void refuse_un_fichier_qui_n_est_pas_une_image() {
        byte[] pdf = "%PDF-1.7".getBytes();
        assertThatThrownBy(() -> Photo.verifier(pdf, 100)).isInstanceOf(PhotoInvalideException.class);
    }

    @Test
    void refuse_une_photo_trop_lourde() {
        byte[] lourde = Arrays.copyOf(JPEG, 6 * 1024 * 1024);
        assertThatThrownBy(() -> Photo.verifier(lourde, 5L * 1024 * 1024))
                .isInstanceOf(PhotoInvalideException.class)
                .hasMessageContaining("5 Mo");
    }

    @Test
    void refuse_une_photo_vide() {
        assertThatThrownBy(() -> Photo.verifier(new byte[0], 100)).isInstanceOf(PhotoInvalideException.class);
    }
}
