package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

/** Échéances et pénalités de retard (EF-36, EF-39, RG-11) — TDD. */
class EcheancierTest {

    private final ReglesRetard regles = new ReglesRetard(5);

    @Test
    void un_bail_de_douze_mois_produit_douze_echeances_mensuelles() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 12, MontantFcfa.de(25_000));
        assertThat(echeances).hasSize(12);
        assertThat(echeances.get(0).dateEcheance()).isEqualTo(LocalDate.of(2027, 1, 15));
        assertThat(echeances.get(0).mois()).isEqualTo(YearMonth.of(2027, 1));
        assertThat(echeances.get(11).dateEcheance()).isEqualTo(LocalDate.of(2027, 12, 15));
        assertThat(echeances).allMatch(e -> e.montant().equals(MontantFcfa.de(25_000)) && !e.payee());
    }

    @Test
    void une_echeance_en_fin_de_mois_reste_dans_son_mois() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 31), 2, MontantFcfa.de(25_000));
        assertThat(echeances.get(1).dateEcheance()).isEqualTo(LocalDate.of(2027, 2, 28));
    }

    @Test
    void une_duree_nulle_est_refusee() {
        assertThatThrownBy(() -> Echeancier.generer(LocalDate.of(2027, 1, 1), 0, MontantFcfa.de(25_000)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void statut_a_payer_avant_l_echeance_et_en_retard_des_le_lendemain() {
        Echeance e = Echeance.nouvelle(YearMonth.of(2027, 1), LocalDate.of(2027, 1, 15), MontantFcfa.de(25_000));
        assertThat(regles.statut(e, LocalDate.of(2027, 1, 15))).isEqualTo(StatutEcheance.A_PAYER);
        assertThat(regles.statut(e, LocalDate.of(2027, 1, 16))).isEqualTo(StatutEcheance.EN_RETARD);
        assertThat(regles.statut(e.payer("Q-1"), LocalDate.of(2027, 3, 1))).isEqualTo(StatutEcheance.PAYE);
    }

    @Test
    void pas_de_penalite_pendant_le_delai_de_grace() {
        Echeance e = Echeance.nouvelle(YearMonth.of(2027, 1), LocalDate.of(2027, 1, 15), MontantFcfa.de(25_000));
        assertThat(regles.penalite(e, LocalDate.of(2027, 1, 20), MontantFcfa.de(2_000))).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void penalite_du_bail_apres_le_delai_de_grace() {
        Echeance e = Echeance.nouvelle(YearMonth.of(2027, 1), LocalDate.of(2027, 1, 15), MontantFcfa.de(25_000));
        assertThat(regles.penalite(e, LocalDate.of(2027, 1, 21), MontantFcfa.de(2_000))).isEqualTo(MontantFcfa.de(2_000));
    }

    @Test
    void aucune_penalite_sur_une_echeance_payee() {
        Echeance e = Echeance.nouvelle(YearMonth.of(2027, 1), LocalDate.of(2027, 1, 15), MontantFcfa.de(25_000)).payer("Q-1");
        assertThat(regles.penalite(e, LocalDate.of(2027, 3, 1), MontantFcfa.de(2_000))).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void payer_un_mois_couvre_la_premiere_echeance_impayee_avec_sa_penalite() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 12, MontantFcfa.de(25_000));
        echeances.set(0, echeances.get(0).payer("Q-1"));

        AppelLoyer appel = Echeancier.appel(echeances, PeriodeLoyer.MOIS, LocalDate.of(2027, 2, 25), regles, MontantFcfa.de(2_000));

        assertThat(appel.moisCouverts()).containsExactly(YearMonth.of(2027, 2));
        assertThat(appel.loyer()).isEqualTo(MontantFcfa.de(25_000));
        assertThat(appel.penalite()).isEqualTo(MontantFcfa.de(2_000));
        assertThat(appel.total()).isEqualTo(MontantFcfa.de(27_000));
    }

    @Test
    void payer_une_annee_couvre_douze_echeances_au_prix_de_douze_loyers() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 12, MontantFcfa.de(25_000));

        AppelLoyer appel = Echeancier.appel(echeances, PeriodeLoyer.ANNEE, LocalDate.of(2027, 1, 10), regles, MontantFcfa.de(2_000));

        assertThat(appel.moisCouverts()).hasSize(12);
        assertThat(appel.loyer()).isEqualTo(MontantFcfa.de(25_000).annuel());
        assertThat(appel.penalite()).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void une_annee_est_refusee_s_il_reste_moins_de_douze_echeances() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 6, MontantFcfa.de(25_000));
        assertThatThrownBy(() -> Echeancier.appel(echeances, PeriodeLoyer.ANNEE, LocalDate.of(2027, 1, 10), regles, MontantFcfa.ZERO))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rien_a_payer_quand_tout_est_paye() {
        List<Echeance> echeances = Echeancier.generer(LocalDate.of(2027, 1, 15), 1, MontantFcfa.de(25_000));
        echeances.set(0, echeances.get(0).payer("Q-1"));
        assertThatThrownBy(() -> Echeancier.appel(echeances, PeriodeLoyer.MOIS, LocalDate.of(2027, 1, 10), regles, MontantFcfa.ZERO))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void relances_a_j_moins_3_puis_j_plus_1_et_j_plus_7() {
        Echeance e = Echeance.nouvelle(YearMonth.of(2027, 1), LocalDate.of(2027, 1, 15), MontantFcfa.de(25_000));
        assertThat(regles.relancesDues(e, LocalDate.of(2027, 1, 11))).isEmpty();
        assertThat(regles.relancesDues(e, LocalDate.of(2027, 1, 12))).containsExactly(EtapeRelance.J_MOINS_3);
        assertThat(regles.relancesDues(e, LocalDate.of(2027, 1, 16))).containsExactly(EtapeRelance.J_PLUS_1);
        assertThat(regles.relancesDues(e, LocalDate.of(2027, 1, 25))).containsExactly(EtapeRelance.J_PLUS_1, EtapeRelance.J_PLUS_7);
        assertThat(regles.relancesDues(e.payer("Q-1"), LocalDate.of(2027, 1, 25))).isEmpty();
    }
}
