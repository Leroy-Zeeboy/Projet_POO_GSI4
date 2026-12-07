package fr.logecampus.cite.domaine.classement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** EF-52 : classement automatique par score pondéré, reproductible (critère d'acceptation 9). */
class ClassementTest {

    private static final Criteres CRITERES = new Criteres(new Ponderations(40, 35, 25), 300);
    private static final Instant LUNDI = Instant.parse("2026-12-07T08:00:00Z");

    @Test
    void le_score_additionne_les_notes_ponderees_des_trois_criteres() {
        CandidatAClasser candidat = candidat(LUNDI, true, 150, SituationSociale.GRANDE_DIFFICULTE);

        // 40 × 100 (inscription active) + 35 × 50 (150 km sur 300) + 25 × 100 (grande difficulté)
        assertThat(CRITERES.score(candidat)).isEqualTo(8_250);
    }

    @Test
    void l_eloignement_est_plafonne() {
        CandidatAClasser loin = candidat(LUNDI, false, 900, SituationSociale.AUCUNE_DIFFICULTE);
        CandidatAClasser auPlafond = candidat(LUNDI, false, 300, SituationSociale.AUCUNE_DIFFICULTE);

        assertThat(CRITERES.score(loin)).isEqualTo(CRITERES.score(auPlafond)).isEqualTo(3_500);
    }

    @Test
    void une_inscription_inactive_et_sans_difficulte_proche_du_campus_vaut_zero() {
        assertThat(CRITERES.score(candidat(LUNDI, false, 0, SituationSociale.AUCUNE_DIFFICULTE))).isZero();
    }

    @Test
    void le_classement_est_par_score_decroissant_avec_rangs_consecutifs() {
        CandidatAClasser faible = candidat(LUNDI, false, 30, SituationSociale.AUCUNE_DIFFICULTE);
        CandidatAClasser fort = candidat(LUNDI, true, 300, SituationSociale.GRANDE_DIFFICULTE);
        CandidatAClasser moyen = candidat(LUNDI, true, 60, SituationSociale.DIFFICULTE_MODEREE);

        List<LigneClassement> lignes = Classement.classer(List.of(faible, moyen, fort), CRITERES);

        assertThat(lignes).extracting(LigneClassement::candidatureId)
                .containsExactly(fort.candidatureId(), moyen.candidatureId(), faible.candidatureId());
        assertThat(lignes).extracting(LigneClassement::rang).containsExactly(1, 2, 3);
        assertThat(lignes.get(0).score()).isEqualTo(10_000);
    }

    @Test
    void a_score_egal_la_candidature_deposee_la_premiere_passe_devant() {
        CandidatAClasser tardive = candidat(LUNDI.plusSeconds(60), true, 100, SituationSociale.DIFFICULTE_MODEREE);
        CandidatAClasser precoce = candidat(LUNDI, true, 100, SituationSociale.DIFFICULTE_MODEREE);

        List<LigneClassement> lignes = Classement.classer(List.of(tardive, precoce), CRITERES);

        assertThat(lignes).extracting(LigneClassement::candidatureId)
                .containsExactly(precoce.candidatureId(), tardive.candidatureId());
        assertThat(lignes).extracting(LigneClassement::rang).containsExactly(1, 2);
    }

    @Test
    void a_score_et_depot_egaux_l_identifiant_departage() {
        CandidatAClasser a = new CandidatAClasser(UUID.fromString("00000000-0000-0000-0000-00000000000a"), LUNDI,
                true, 100, SituationSociale.AUCUNE_DIFFICULTE);
        CandidatAClasser b = new CandidatAClasser(UUID.fromString("00000000-0000-0000-0000-00000000000b"), LUNDI,
                true, 100, SituationSociale.AUCUNE_DIFFICULTE);

        assertThat(Classement.classer(List.of(b, a), CRITERES)).extracting(LigneClassement::candidatureId)
                .containsExactly(a.candidatureId(), b.candidatureId());
    }

    @Test
    void le_classement_est_reproductible_quel_que_soit_l_ordre_d_entree() {
        List<CandidatAClasser> candidats = new ArrayList<>();
        Random alea = new Random(42);
        for (int i = 0; i < 200; i++) {
            candidats.add(candidat(LUNDI.plusSeconds(alea.nextInt(5)), alea.nextBoolean(), alea.nextInt(400),
                    SituationSociale.values()[alea.nextInt(3)]));
        }
        List<LigneClassement> reference = Classement.classer(candidats, CRITERES);

        for (int essai = 0; essai < 20; essai++) {
            List<CandidatAClasser> melanges = new ArrayList<>(candidats);
            Collections.shuffle(melanges, new Random(essai));
            assertThat(Classement.classer(melanges, CRITERES)).isEqualTo(reference);
        }
    }

    @Test
    void les_ponderations_publiees_changent_l_ordre() {
        CandidatAClasser eloigne = candidat(LUNDI, false, 300, SituationSociale.AUCUNE_DIFFICULTE);
        CandidatAClasser defavorise = candidat(LUNDI, false, 0, SituationSociale.GRANDE_DIFFICULTE);

        Criteres eloignementPrioritaire = new Criteres(new Ponderations(0, 60, 40), 300);
        Criteres socialPrioritaire = new Criteres(new Ponderations(0, 40, 60), 300);

        assertThat(Classement.classer(List.of(eloigne, defavorise), eloignementPrioritaire).get(0).candidatureId())
                .isEqualTo(eloigne.candidatureId());
        assertThat(Classement.classer(List.of(eloigne, defavorise), socialPrioritaire).get(0).candidatureId())
                .isEqualTo(defavorise.candidatureId());
    }

    @Test
    void un_classement_vide_est_vide() {
        assertThat(Classement.classer(List.of(), CRITERES)).isEmpty();
    }

    @Test
    void des_ponderations_negatives_ou_toutes_nulles_sont_refusees() {
        assertThatThrownBy(() -> new Ponderations(-1, 50, 51)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Ponderations(0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Criteres(new Ponderations(1, 1, 1), 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void un_eloignement_negatif_est_refuse() {
        assertThatThrownBy(() -> candidat(LUNDI, true, -5, SituationSociale.AUCUNE_DIFFICULTE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static CandidatAClasser candidat(Instant depot, boolean inscriptionActive, int km, SituationSociale s) {
        return new CandidatAClasser(UUID.randomUUID(), depot, inscriptionActive, km, s);
    }
}
