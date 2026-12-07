package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

/** Retraits du bailleur (EF-41, RG-10) — TDD. */
class ReglesRetraitTest {

    @Test
    void un_retrait_inferieur_au_solde_et_aux_liquidites_est_accepte() {
        assertThatCode(() -> ReglesRetrait.verifier(true, MontantFcfa.de(10_000), MontantFcfa.de(10_000), MontantFcfa.de(50_000)))
                .doesNotThrowAnyException();
    }

    @Test
    void un_retrait_superieur_au_solde_est_refuse() {
        assertThatThrownBy(() -> ReglesRetrait.verifier(true, MontantFcfa.de(10_001), MontantFcfa.de(10_000), MontantFcfa.de(50_000)))
                .isInstanceOf(SoldeInsuffisantException.class);
    }

    @Test
    void un_retrait_superieur_aux_liquidites_de_la_collecte_est_refuse() {
        assertThatThrownBy(() -> ReglesRetrait.verifier(true, MontantFcfa.de(8_000), MontantFcfa.de(10_000), MontantFcfa.de(5_000)))
                .isInstanceOf(LiquiditesInsuffisantesException.class);
    }

    @Test
    void un_bailleur_non_valide_ne_peut_rien_retirer() {
        assertThatThrownBy(() -> ReglesRetrait.verifier(false, MontantFcfa.de(1), MontantFcfa.de(10_000), MontantFcfa.de(50_000)))
                .isInstanceOf(BailleurNonValideException.class);
    }

    @Test
    void un_retrait_nul_est_refuse() {
        assertThatThrownBy(() -> ReglesRetrait.verifier(true, MontantFcfa.ZERO, MontantFcfa.de(10_000), MontantFcfa.de(50_000)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void le_retrait_suit_le_cycle_en_attente_puis_confirme_ou_echec() {
        assertThatCode(() -> StatutDecaissement.EN_ATTENTE.confirmer()).doesNotThrowAnyException();
        assertThatCode(() -> StatutDecaissement.EN_ATTENTE.echouer()).doesNotThrowAnyException();
        assertThatThrownBy(StatutDecaissement.CONFIRME::echouer)
                .isInstanceOf(fr.logecampus.commun.etat.TransitionInterditeException.class);
    }
}
