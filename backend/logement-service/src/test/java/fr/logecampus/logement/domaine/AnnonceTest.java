package fr.logecampus.logement.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.etat.TransitionInterditeException;
import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Campus;
import fr.logecampus.logement.domaine.annonce.Caracteristiques;
import fr.logecampus.logement.domaine.annonce.Equipement;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.annonce.TypeLogement;
import fr.logecampus.logement.domaine.commun.AccesRefuseException;

/** Cycle de vie de l'annonce (EF-14), loyer annuel (EF-18), réservation en ligne (RG-05). */
class AnnonceTest {

    private static final UUID BAILLEUR = UUID.randomUUID();

    @Test
    void une_annonce_publiee_se_reserve_se_loue_puis_se_libere() {
        Annonce annonce = annonce(MontantFcfa.de(50_000));

        annonce.reserver();
        assertThat(annonce.etat()).isEqualTo(EtatAnnonce.RESERVEE);
        assertThat(annonce.placesRestantes()).isZero();
        assertThat(annonce.reservationEnLigne()).isFalse();

        annonce.louer();
        assertThat(annonce.etat()).isEqualTo(EtatAnnonce.LOUEE);
        assertThat(annonce.placesRestantes()).isZero();

        annonce.liberer();
        assertThat(annonce.etat()).isEqualTo(EtatAnnonce.PUBLIEE);
        assertThat(annonce.placesRestantes()).isEqualTo(1);
    }

    @Test
    void une_annonce_louee_ou_reservee_ne_s_archive_pas() {
        Annonce annonce = annonce(MontantFcfa.de(50_000));
        annonce.reserver();

        assertThatThrownBy(annonce::archiver).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(annonce::reserver).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void une_annonce_suspendue_sort_du_catalogue_et_peut_etre_retablie() {
        Annonce annonce = annonce(MontantFcfa.de(50_000));

        annonce.suspendre();
        assertThat(annonce.etat().auCatalogue()).isFalse();
        assertThatThrownBy(annonce::reserver).isInstanceOf(TransitionInterditeException.class);

        annonce.retablir();
        assertThat(annonce.etat()).isEqualTo(EtatAnnonce.PUBLIEE);
    }

    @Test
    void sans_caution_la_reservation_en_ligne_n_est_pas_proposee() {
        assertThat(annonce(null).reservationEnLigne()).isFalse();
        assertThat(annonce(MontantFcfa.de(50_000)).reservationEnLigne()).isTrue();
    }

    @Test
    void le_loyer_annuel_vaut_douze_loyers_mensuels() {
        assertThat(annonce(null).loyerAnnuel()).isEqualTo(MontantFcfa.de(300_000));
    }

    @Test
    void le_loyer_mensuel_est_d_au_moins_1000_fcfa() {
        assertThatThrownBy(() -> caracteristiques(MontantFcfa.de(999), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void seul_le_proprietaire_gere_son_annonce() {
        Annonce annonce = annonce(null);

        assertThatThrownBy(() -> annonce.verifierProprietaire(UUID.randomUUID()))
                .isInstanceOf(AccesRefuseException.class);
    }

    private static Annonce annonce(MontantFcfa caution) {
        return Annonce.publier(UUID.randomUUID(), BAILLEUR, caracteristiques(MontantFcfa.de(25_000), caution),
                Instant.parse("2026-12-02T10:00:00Z"));
    }

    static Caracteristiques caracteristiques(MontantFcfa loyer, MontantFcfa caution) {
        return new Caracteristiques("Studio Ngoa-Ekellé", TypeLogement.STUDIO, Campus.YAOUNDE_1, "Ngoa-Ekellé", 8, 1,
                loyer, caution, 1, true, Set.of(Equipement.FORAGE), null);
    }
}
