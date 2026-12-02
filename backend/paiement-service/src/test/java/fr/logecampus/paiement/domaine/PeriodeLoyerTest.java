package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

class PeriodeLoyerTest {

    @Test
    void payer_un_mois_coute_un_loyer() {
        assertThat(PeriodeLoyer.MOIS.montantPour(MontantFcfa.de(30_000))).isEqualTo(MontantFcfa.de(30_000));
    }

    @Test
    void payer_une_annee_coute_douze_loyers() {
        assertThat(PeriodeLoyer.ANNEE.montantPour(MontantFcfa.de(30_000))).isEqualTo(MontantFcfa.de(360_000));
    }
}
