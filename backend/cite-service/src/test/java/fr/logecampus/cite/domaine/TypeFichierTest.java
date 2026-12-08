package fr.logecampus.cite.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** Type réel des fichiers lu dans les premiers octets (AGENTS.md, section 10). */
class TypeFichierTest {

    @Test
    void reconnait_les_images_et_le_pdf() {
        assertThat(TypeFichier.detecter(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0})).contains(TypeFichier.JPEG);
        assertThat(TypeFichier.detecter(new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}))
                .contains(TypeFichier.PNG);
        assertThat(TypeFichier.detecter("RIFF0000WEBPVP8 ".getBytes(StandardCharsets.US_ASCII))).contains(TypeFichier.WEBP);
        assertThat(TypeFichier.detecter("%PDF-1.7".getBytes(StandardCharsets.US_ASCII))).contains(TypeFichier.PDF);
    }

    @Test
    void refuse_un_executable_ou_un_fichier_trop_court() {
        assertThat(TypeFichier.detecter("MZ\u0090\u0000".getBytes(StandardCharsets.ISO_8859_1))).isEmpty();
        assertThat(TypeFichier.detecter(new byte[] {(byte) 0xFF})).isEmpty();
        assertThat(TypeFichier.PDF.estImage()).isFalse();
    }
}
