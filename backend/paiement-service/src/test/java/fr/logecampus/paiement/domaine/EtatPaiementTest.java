package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.etat.TransitionInterditeException;

/** Cycle de vie d'un paiement (patron State, RG-09). */
class EtatPaiementTest {

    @Test
    void un_paiement_en_attente_peut_etre_confirme_ou_echouer() {
        assertThat(StatutPaiement.EN_ATTENTE.confirmer()).isEqualTo(StatutPaiement.CONFIRME);
        assertThat(StatutPaiement.EN_ATTENTE.echouer()).isEqualTo(StatutPaiement.ECHEC);
    }

    @Test
    void un_paiement_en_echec_ne_peut_plus_etre_confirme_ni_rembourse() {
        assertThatThrownBy(StatutPaiement.ECHEC::confirmer).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(StatutPaiement.ECHEC::rembourser).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void seul_un_paiement_confirme_peut_etre_rembourse() {
        assertThat(StatutPaiement.CONFIRME.rembourser()).isEqualTo(StatutPaiement.REMBOURSE);
        assertThatThrownBy(StatutPaiement.EN_ATTENTE::rembourser).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(StatutPaiement.REMBOURSE::rembourser).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void un_paiement_confirme_ne_peut_pas_echouer_ensuite() {
        assertThatThrownBy(StatutPaiement.CONFIRME::echouer).isInstanceOf(TransitionInterditeException.class);
    }
}
