package fr.logecampus.cite.domaine.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.cite.domaine.classement.Criteres;
import fr.logecampus.cite.domaine.classement.Ponderations;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.etat.TransitionInterditeException;

/** EF-49, RG-14 : critères publiés dès la création, avant l'ouverture. */
class SessionCandidaturesTest {

    private static final Instant T0 = Instant.parse("2026-12-07T08:00:00Z");

    @Test
    void une_session_cree_est_fermee_avec_ses_criteres_deja_publies() {
        SessionCandidatures session = nouvelle();

        assertThat(session.etat()).isEqualTo(EtatSession.FERMEE);
        assertThat(session.criteresPubliesLe()).isEqualTo(T0);
        assertThatThrownBy(session::verifierDepotPossible).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void le_cycle_suit_ouverture_cloture_puis_validation_de_la_liste() {
        SessionCandidatures session = nouvelle();

        session.ouvrir(T0.plusSeconds(1));
        session.verifierDepotPossible();
        assertThatThrownBy(session::verifierAttributionPossible).isInstanceOf(TransitionInterditeException.class);

        session.cloturer(T0.plusSeconds(2));
        assertThatThrownBy(session::verifierDepotPossible).isInstanceOf(TransitionInterditeException.class);

        session.validerListe(T0.plusSeconds(3));
        session.verifierAttributionPossible();
        assertThat(session.etat()).isEqualTo(EtatSession.LISTE_VALIDEE);
    }

    @Test
    void on_ne_valide_pas_la_liste_d_une_session_ouverte() {
        SessionCandidatures session = nouvelle();
        session.ouvrir(T0);

        assertThatThrownBy(() -> session.validerListe(T0)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void une_session_sans_chambre_est_refusee() {
        assertThatThrownBy(() -> SessionCandidatures.creer(UUID.randomUUID(), "Cité A", "2026-2027", 0,
                MontantFcfa.de(10_000), new Criteres(new Ponderations(1, 1, 1), 300), T0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static SessionCandidatures nouvelle() {
        return SessionCandidatures.creer(UUID.randomUUID(), "Cité universitaire de Ngoa-Ekellé", "2026-2027", 40,
                MontantFcfa.de(15_000), new Criteres(new Ponderations(40, 35, 25), 300), T0);
    }
}
