package fr.logecampus.cite.domaine.candidature;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.cite.domaine.classement.SituationSociale;
import fr.logecampus.commun.etat.TransitionInterditeException;

/** EF-50, 51, 53, 55 : cycle de vie d'une candidature en cité et délai pour accepter la chambre. */
class CandidatureTest {

    private static final Instant T0 = Instant.parse("2026-12-07T08:00:00Z");
    private static final Duration DELAI = Duration.ofHours(72);

    @Test
    void une_nouvelle_candidature_est_a_completer() {
        assertThat(nouvelle().etat()).isEqualTo(EtatCandidature.A_COMPLETER);
    }

    @Test
    void le_depot_exige_au_moins_une_piece_justificative() {
        Candidature candidature = nouvelle();

        assertThatThrownBy(() -> candidature.deposer(T0)).isInstanceOf(PieceManquanteException.class);
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.A_COMPLETER);
    }

    @Test
    void une_candidature_complete_est_deposee_puis_mise_en_etude() {
        Candidature candidature = nouvelle();
        candidature.ajouterPiece("cite/pieces/certificat.pdf");
        candidature.deposer(T0);
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.DEPOSEE);
        assertThat(candidature.deposeeLe()).isEqualTo(T0);

        candidature.mettreEnEtude();
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.EN_ETUDE);
    }

    @Test
    void on_ne_peut_plus_ajouter_de_piece_apres_le_depot() {
        Candidature candidature = deposee();

        assertThatThrownBy(() -> candidature.ajouterPiece("autre.pdf")).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void hors_liste_la_candidature_passe_en_liste_d_attente_avec_son_rang() {
        Candidature candidature = enEtude();

        candidature.fixerRang(12, 5_000, false);

        assertThat(candidature.etat()).isEqualTo(EtatCandidature.LISTE_ATTENTE);
        assertThat(candidature.rang()).isEqualTo(12);
        assertThat(candidature.score()).isEqualTo(5_000);
    }

    @Test
    void l_attribution_fixe_la_chambre_et_la_date_limite() {
        Candidature candidature = enEtude();
        candidature.fixerRang(1, 9_000, true);

        candidature.attribuer("B-104", T0, DELAI);

        assertThat(candidature.etat()).isEqualTo(EtatCandidature.ATTRIBUEE);
        assertThat(candidature.chambre()).isEqualTo("B-104");
        assertThat(candidature.dateLimiteAcceptation()).isEqualTo(T0.plus(DELAI));
    }

    @Test
    void une_candidature_en_liste_d_attente_peut_recevoir_une_chambre_liberee() {
        Candidature candidature = enEtude();
        candidature.fixerRang(4, 4_000, false);

        candidature.attribuer("B-104", T0, DELAI);

        assertThat(candidature.etat()).isEqualTo(EtatCandidature.ATTRIBUEE);
    }

    @Test
    void l_acceptation_dans_le_delai_est_horodatee() {
        Candidature candidature = attribuee();

        candidature.accepter(T0.plus(Duration.ofHours(10)));

        assertThat(candidature.accepteeLe()).isEqualTo(T0.plus(Duration.ofHours(10)));
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.ATTRIBUEE);
    }

    @Test
    void l_acceptation_apres_le_delai_est_refusee() {
        Candidature candidature = attribuee();

        assertThatThrownBy(() -> candidature.accepter(T0.plus(DELAI).plusSeconds(1)))
                .isInstanceOf(DelaiDepasseException.class);
        assertThat(candidature.accepteeLe()).isNull();
    }

    @Test
    void le_delai_depasse_sans_acceptation_vaut_desistement() {
        Candidature candidature = attribuee();

        assertThat(candidature.expirerSiDelaiDepasse(T0.plus(DELAI))).isFalse();
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.ATTRIBUEE);

        assertThat(candidature.expirerSiDelaiDepasse(T0.plus(DELAI).plusSeconds(1))).isTrue();
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.DESISTEE);
    }

    @Test
    void une_attribution_acceptee_n_expire_pas() {
        Candidature candidature = attribuee();
        candidature.accepter(T0.plusSeconds(60));

        assertThat(candidature.expirerSiDelaiDepasse(T0.plus(Duration.ofDays(30)))).isFalse();
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.ATTRIBUEE);
    }

    @Test
    void le_desistement_libere_la_chambre() {
        Candidature candidature = attribuee();

        String liberee = candidature.desister();

        assertThat(liberee).isEqualTo("B-104");
        assertThat(candidature.etat()).isEqualTo(EtatCandidature.DESISTEE);
    }

    @Test
    void une_candidature_rejetee_ne_peut_pas_recevoir_de_chambre() {
        Candidature candidature = enEtude();
        candidature.rejeter("Pièces illisibles");

        assertThat(candidature.etat()).isEqualTo(EtatCandidature.REJETEE);
        assertThatThrownBy(() -> candidature.attribuer("B-104", T0, DELAI))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void une_candidature_non_deposee_ne_peut_pas_etre_attribuee() {
        assertThatThrownBy(() -> nouvelle().attribuer("B-104", T0, DELAI))
                .isInstanceOf(TransitionInterditeException.class);
    }

    private static Candidature nouvelle() {
        return Candidature.nouvelle(UUID.randomUUID(), UUID.randomUUID(), "etudiant-1", "17A1234", NiveauEtude.LICENCE_2,
                true, 120, SituationSociale.DIFFICULTE_MODEREE);
    }

    private static Candidature deposee() {
        Candidature candidature = nouvelle();
        candidature.ajouterPiece("cite/pieces/certificat.pdf");
        candidature.deposer(T0);
        return candidature;
    }

    private static Candidature enEtude() {
        Candidature candidature = deposee();
        candidature.mettreEnEtude();
        return candidature;
    }

    private static Candidature attribuee() {
        Candidature candidature = enEtude();
        candidature.fixerRang(1, 9_000, true);
        candidature.attribuer("B-104", T0, DELAI);
        return candidature;
    }
}
