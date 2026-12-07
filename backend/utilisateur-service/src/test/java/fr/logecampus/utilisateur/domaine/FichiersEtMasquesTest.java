package fr.logecampus.utilisateur.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import fr.logecampus.utilisateur.domaine.commun.NumeroMasque;
import fr.logecampus.utilisateur.domaine.commun.TypeFichier;

/** Type réel des fichiers (AGENTS.md, section 10) et masquage des numéros (RG-02). */
class FichiersEtMasquesTest {

    @Test
    void le_type_est_lu_dans_le_contenu_et_non_dans_le_nom() {
        assertThat(TypeFichier.detecter(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00})).contains(TypeFichier.JPEG);
        assertThat(TypeFichier.detecter("%PDF-1.7".getBytes())).contains(TypeFichier.PDF);
        assertThat(TypeFichier.detecter("<html>".getBytes())).isEmpty();
        assertThat(TypeFichier.detecter(new byte[0])).isEmpty();
    }

    @Test
    void un_numero_masque_ne_garde_que_deux_chiffres_de_chaque_cote() {
        assertThat(NumeroMasque.masquer("677123456")).isEqualTo("67•••••56");
        assertThat(NumeroMasque.masquer("237691234567")).isEqualTo("69•••••67");
    }
}
