package fr.logecampus.commun.argent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MontantFcfaTest {

    @Test
    void le_loyer_annuel_vaut_douze_mois() {
        assertThat(MontantFcfa.de(25_000).annuel()).isEqualTo(MontantFcfa.de(300_000));
    }

    @Test
    void un_montant_ne_peut_pas_etre_negatif() {
        assertThatThrownBy(() -> MontantFcfa.de(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void retirer_plus_que_le_solde_est_refuse() {
        assertThatThrownBy(() -> MontantFcfa.de(1_000).moins(MontantFcfa.de(1_500)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
