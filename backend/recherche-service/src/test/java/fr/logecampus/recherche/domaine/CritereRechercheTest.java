package fr.logecampus.recherche.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Bascule mensuel/annuel (EF-18) et message d'aide sans résultat (EF-19). */
class CritereRechercheTest {

    @Test
    void un_budget_annuel_se_compare_au_loyer_mensuel_fois_douze() {
        CritereRecherche c = CritereRecherche.builder().budgetMax(360_000L).periode(Periode.ANNEE).build();
        assertThat(c.loyerMensuelMax()).isEqualTo(30_000L);
    }

    @Test
    void un_budget_annuel_non_divisible_arrondit_vers_le_bas() {
        CritereRecherche c = CritereRecherche.builder().budgetMax(100_000L).periode(Periode.ANNEE).build();
        assertThat(c.loyerMensuelMax()).isEqualTo(8_333L);
    }

    @Test
    void un_budget_mensuel_est_compare_tel_quel() {
        assertThat(CritereRecherche.builder().budgetMax(25_000L).build().loyerMensuelMax()).isEqualTo(25_000L);
        assertThat(CritereRecherche.builder().build().loyerMensuelMax()).isNull();
    }

    @Test
    void sans_resultat_les_conseils_suivent_les_filtres_utilises() {
        CritereRecherche c = CritereRecherche.builder().budgetMax(10_000L).type("STUDIO").distanceMax(5)
                .equipements(Set.of("PARKING")).build();
        assertThat(Conseils.pour(c, 0)).containsExactly(
                Conseil.AUGMENTER_BUDGET, Conseil.CHANGER_TYPE, Conseil.ELARGIR_DISTANCE, Conseil.RETIRER_EQUIPEMENTS);
    }

    @Test
    void aucun_conseil_quand_il_y_a_des_resultats() {
        assertThat(Conseils.pour(CritereRecherche.builder().budgetMax(1L).build(), 3)).isEmpty();
        assertThat(Conseils.pour(CritereRecherche.builder().build(), 0)).isEqualTo(List.of(Conseil.AUGMENTER_BUDGET, Conseil.CHANGER_TYPE));
    }
}
