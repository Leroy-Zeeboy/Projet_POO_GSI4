package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** RG-02, EF-41 : seuls les 2 premiers et 2 derniers chiffres restent visibles. */
class NumeroMasqueTest {

    @Test
    void masque_le_milieu_du_numero() {
        assertThat(NumeroMasque.masquer("677123456")).isEqualTo("67•••••56");
        assertThat(NumeroMasque.masquer("237677123456")).isEqualTo("67•••••56");
    }

    @Test
    void un_numero_absent_reste_absent() {
        assertThat(NumeroMasque.masquer(null)).isNull();
    }
}
