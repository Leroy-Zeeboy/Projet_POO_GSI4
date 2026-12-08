package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

/** Caution restituée = caution − dégradations − loyers impayés, jamais négative (EF-42, RG-12) — TDD. */
class DecompteCautionTest {

    @Test
    void sans_degradation_ni_impaye_la_caution_est_rendue_en_entier() {
        DecompteCaution d = DecompteCaution.calculer(MontantFcfa.de(50_000), MontantFcfa.ZERO, MontantFcfa.ZERO);
        assertThat(d.montantRestitue()).isEqualTo(MontantFcfa.de(50_000));
    }

    @Test
    void les_degradations_et_les_impayes_sont_deduits() {
        DecompteCaution d = DecompteCaution.calculer(MontantFcfa.de(50_000), MontantFcfa.de(12_000), MontantFcfa.de(25_000));
        assertThat(d.montantRestitue()).isEqualTo(MontantFcfa.de(13_000));
        assertThat(d.degradations()).isEqualTo(MontantFcfa.de(12_000));
        assertThat(d.loyersImpayes()).isEqualTo(MontantFcfa.de(25_000));
    }

    @Test
    void la_restitution_n_est_jamais_negative() {
        DecompteCaution d = DecompteCaution.calculer(MontantFcfa.de(50_000), MontantFcfa.de(40_000), MontantFcfa.de(25_000));
        assertThat(d.montantRestitue()).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void les_loyers_impayes_sont_ceux_echus_a_la_date_de_sortie() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 12, MontantFcfa.de(25_000));
        echeances.set(0, echeances.get(0).payer("Q-1"));
        // Sortie le 20 mars : février et mars sont échus et impayés ; avril et suivants ne sont pas dus.
        assertThat(DecompteCaution.loyersImpayes(echeances, LocalDate.of(2027, 3, 20))).isEqualTo(MontantFcfa.de(50_000));
        assertThat(echeances.get(1).mois()).isEqualTo(YearMonth.of(2027, 2));
    }
}
