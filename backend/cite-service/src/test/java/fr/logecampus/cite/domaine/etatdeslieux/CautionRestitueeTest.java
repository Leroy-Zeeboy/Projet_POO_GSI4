package fr.logecampus.cite.domaine.etatdeslieux;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

/** EF-54 : restitution de la caution calculée à partir des états des lieux d'entrée et de sortie. */
class CautionRestitueeTest {

    private static final MontantFcfa CAUTION = MontantFcfa.de(30_000);

    @Test
    void sans_degradation_la_caution_est_rendue_en_entier() {
        List<ElementConstate> entree = List.of(bon("PORTE"), bon("LIT"));
        List<ElementConstate> sortie = List.of(bon("PORTE"), usage("LIT"));

        assertThat(CautionRestituee.calculer(CAUTION, entree, sortie)).isEqualTo(CAUTION);
    }

    @Test
    void une_degradation_constatee_a_la_sortie_est_retenue() {
        List<ElementConstate> entree = List.of(bon("PORTE"), bon("LIT"), bon("FENETRE"));
        List<ElementConstate> sortie = List.of(degrade("PORTE", 8_000), bon("LIT"), degrade("FENETRE", 5_000));

        assertThat(CautionRestituee.calculer(CAUTION, entree, sortie)).isEqualTo(MontantFcfa.de(17_000));
    }

    @Test
    void une_degradation_deja_presente_a_l_entree_n_est_pas_retenue() {
        List<ElementConstate> entree = List.of(degrade("PORTE", 0), bon("LIT"));
        List<ElementConstate> sortie = List.of(degrade("PORTE", 8_000), bon("LIT"));

        assertThat(CautionRestituee.calculer(CAUTION, entree, sortie)).isEqualTo(CAUTION);
    }

    @Test
    void l_usure_normale_n_est_pas_retenue_meme_si_un_montant_est_saisi() {
        List<ElementConstate> entree = List.of(bon("MURS"));
        List<ElementConstate> sortie = List.of(new ElementConstate("MURS", EtatElement.USAGE_NORMAL, MontantFcfa.de(4_000)));

        assertThat(CautionRestituee.calculer(CAUTION, entree, sortie)).isEqualTo(CAUTION);
    }

    @Test
    void les_retenues_ne_rendent_jamais_un_montant_negatif() {
        List<ElementConstate> entree = List.of(bon("PORTE"), bon("LIT"));
        List<ElementConstate> sortie = List.of(degrade("PORTE", 25_000), degrade("LIT", 20_000));

        assertThat(CautionRestituee.calculer(CAUTION, entree, sortie)).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void les_deux_etats_des_lieux_doivent_porter_sur_les_memes_elements() {
        List<ElementConstate> entree = List.of(bon("PORTE"));
        List<ElementConstate> sortie = List.of(bon("PORTE"), bon("LIT"));

        assertThatThrownBy(() -> CautionRestituee.calculer(CAUTION, entree, sortie))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static ElementConstate bon(String code) {
        return new ElementConstate(code, EtatElement.BON, MontantFcfa.ZERO);
    }

    private static ElementConstate usage(String code) {
        return new ElementConstate(code, EtatElement.USAGE_NORMAL, MontantFcfa.ZERO);
    }

    private static ElementConstate degrade(String code, long retenue) {
        return new ElementConstate(code, EtatElement.DEGRADE, MontantFcfa.de(retenue));
    }
}
