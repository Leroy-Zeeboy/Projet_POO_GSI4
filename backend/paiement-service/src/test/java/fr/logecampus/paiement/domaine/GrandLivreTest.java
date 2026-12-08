package fr.logecampus.paiement.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;

/** Crédit du solde virtuel et paiements en échec (EF-40, RG-09) — TDD. */
class GrandLivreTest {

    private final UUID bailleur = UUID.randomUUID();
    private final UUID logement = UUID.randomUUID();

    @Test
    void une_caution_confirmee_alimente_la_collecte_et_credite_le_bailleur_du_montant_exact() {
        List<Ecriture> ecritures = GrandLivre.ecrituresDeConfirmation(
                TypePaiement.CAUTION, MontantFcfa.de(50_000), bailleur, logement, "MTN-1", "Q-2026-000001");

        assertThat(ecritures).hasSize(2);
        assertThat(GrandLivre.soldeBailleur(ecritures)).isEqualTo(MontantFcfa.de(50_000));
        assertThat(GrandLivre.liquidites(ecritures)).isEqualTo(MontantFcfa.de(50_000));
    }

    @Test
    void un_loyer_confirme_credite_le_bailleur() {
        List<Ecriture> ecritures = GrandLivre.ecrituresDeConfirmation(
                TypePaiement.LOYER, MontantFcfa.de(30_000), bailleur, logement, "OR-1", "Q-2026-000002");
        assertThat(GrandLivre.soldeBailleur(ecritures)).isEqualTo(MontantFcfa.de(30_000));
    }

    @Test
    void l_inscription_reste_a_logecampus_et_ne_credite_aucun_bailleur() {
        List<Ecriture> ecritures = GrandLivre.ecrituresDeConfirmation(
                TypePaiement.INSCRIPTION, MontantFcfa.de(500), null, null, "MTN-2", "Q-2026-000003");
        assertThat(ecritures).hasSize(1);
        assertThat(GrandLivre.soldeBailleur(ecritures)).isEqualTo(MontantFcfa.ZERO);
        assertThat(GrandLivre.liquidites(ecritures)).isEqualTo(MontantFcfa.de(500));
    }

    @Test
    void une_caution_ou_un_loyer_sans_bailleur_est_refuse() {
        assertThatThrownBy(() -> GrandLivre.ecrituresDeConfirmation(
                TypePaiement.LOYER, MontantFcfa.de(30_000), null, logement, "MTN-3", "Q"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void un_paiement_en_echec_ne_produit_aucune_ecriture() {
        assertThat(GrandLivre.ecrituresDEchec()).isEmpty();
    }

    @Test
    void le_solde_additionne_les_credits_et_retire_les_debits() {
        List<Ecriture> ecritures = List.of(
                Ecriture.bailleur(Sens.CREDIT, NatureEcriture.LOYER, MontantFcfa.de(30_000), bailleur, logement, "Q1"),
                Ecriture.bailleur(Sens.CREDIT, NatureEcriture.CAUTION, MontantFcfa.de(50_000), bailleur, logement, "Q2"),
                Ecriture.bailleur(Sens.DEBIT, NatureEcriture.RETRAIT, MontantFcfa.de(20_000), bailleur, null, "R1"),
                Ecriture.bailleur(Sens.CREDIT, NatureEcriture.RETRAIT_ANNULE, MontantFcfa.de(20_000), bailleur, null, "R1"),
                Ecriture.bailleur(Sens.DEBIT, NatureEcriture.RETRAIT, MontantFcfa.de(10_000), bailleur, null, "R2"));
        assertThat(GrandLivre.soldeBailleur(ecritures)).isEqualTo(MontantFcfa.de(70_000));
    }
}
