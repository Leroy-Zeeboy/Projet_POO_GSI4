package fr.logecampus.maintenance.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.etat.TransitionInterditeException;

/** RG-13, EF-45 à EF-48 : ordre des statuts, confirmation, réouverture, délai de traitement. */
class IncidentTest {

    private static final Instant T0 = Instant.parse("2026-12-06T08:00:00Z");
    private static final BailActif BAIL = new BailActif("bail-1", "logement-1", "bailleur-1");

    private Incident nouvelIncident() {
        return Incident.signaler("inc-1", BAIL, "etudiant-1", TypeIncident.PLOMBERIE, "Fuite sous l'évier", null, T0);
    }

    @Test
    void un_signalement_est_recu_avec_le_bail_et_le_bailleur_du_contrat() {
        Incident incident = nouvelIncident();

        assertThat(incident.statut()).isEqualTo(StatutIncident.RECU);
        assertThat(incident.bailleurId()).isEqualTo("bailleur-1");
        assertThat(incident.historique()).extracting(EvenementHistorique::statut).containsExactly(StatutIncident.RECU);
        assertThat(incident.ouvert()).isTrue();
        assertThat(incident.delaiTraitement()).isEmpty();
    }

    @Test
    void la_description_est_obligatoire() {
        assertThatThrownBy(() -> Incident.signaler("i", BAIL, "e", TypeIncident.AUTRE, "  ", null, T0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void les_statuts_avancent_dans_l_ordre_recu_planifie_resolu_puis_confirmation() {
        Incident incident = nouvelIncident();

        incident.planifier("Intervention prévue demain", T0.plusSeconds(86_400), T0.plusSeconds(3_600));
        assertThat(incident.statut()).isEqualTo(StatutIncident.PLANIFIE);
        assertThat(incident.reponseBailleur()).contains("Intervention prévue demain");

        incident.resoudre("Joint remplacé", T0.plusSeconds(90_000));
        assertThat(incident.statut()).isEqualTo(StatutIncident.RESOLU);
        assertThat(incident.ouvert()).isTrue();

        incident.confirmer(T0.plus(Duration.ofHours(30)));
        assertThat(incident.statut()).isEqualTo(StatutIncident.CONFIRME);
        assertThat(incident.ouvert()).isFalse();
        assertThat(incident.historique()).extracting(EvenementHistorique::statut).containsExactly(
                StatutIncident.RECU, StatutIncident.PLANIFIE, StatutIncident.RESOLU, StatutIncident.CONFIRME);
    }

    @Test
    void le_delai_de_traitement_va_du_signalement_a_la_confirmation() {
        Incident incident = nouvelIncident();
        incident.planifier("Demain", null, T0.plusSeconds(60));
        incident.resoudre(null, T0.plusSeconds(120));
        incident.confirmer(T0.plus(Duration.ofMinutes(125)));

        assertThat(incident.delaiTraitement()).contains(Duration.ofMinutes(125));
    }

    @Test
    void on_ne_peut_pas_sauter_l_etape_planifiee() {
        Incident incident = nouvelIncident();

        assertThatThrownBy(() -> incident.resoudre(null, T0)).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> incident.confirmer(T0)).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> incident.rouvrir("Toujours en panne", T0))
                .isInstanceOf(TransitionInterditeException.class);
        assertThat(incident.statut()).isEqualTo(StatutIncident.RECU);
    }

    @Test
    void on_ne_peut_pas_confirmer_avant_la_resolution() {
        Incident incident = nouvelIncident();
        incident.planifier("Demain", null, T0);

        assertThatThrownBy(() -> incident.confirmer(T0)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void un_incident_non_resolu_est_rouvert_puis_replanifie() {
        Incident incident = nouvelIncident();
        incident.planifier("Demain", null, T0);
        incident.resoudre(null, T0.plusSeconds(60));

        incident.rouvrir("La fuite continue", T0.plusSeconds(120));
        assertThat(incident.statut()).isEqualTo(StatutIncident.ROUVERT);
        assertThat(incident.dateResolution()).isEmpty();
        assertThatThrownBy(() -> incident.resoudre(null, T0)).isInstanceOf(TransitionInterditeException.class);

        incident.planifier("Le plombier repasse jeudi", null, T0.plusSeconds(180));
        assertThat(incident.statut()).isEqualTo(StatutIncident.PLANIFIE);
    }

    @Test
    void un_incident_clos_ne_peut_plus_changer() {
        Incident incident = nouvelIncident();
        incident.planifier("Demain", null, T0);
        incident.resoudre(null, T0);
        incident.confirmer(T0);

        assertThatThrownBy(() -> incident.rouvrir("Encore", T0)).isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> incident.planifier("x", null, T0)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void la_planification_exige_une_reponse_et_la_reouverture_un_motif() {
        Incident incident = nouvelIncident();
        assertThatThrownBy(() -> incident.planifier(" ", null, T0)).isInstanceOf(IllegalArgumentException.class);
        incident.planifier("Demain", null, T0);
        incident.resoudre(null, T0);
        assertThatThrownBy(() -> incident.rouvrir("", T0)).isInstanceOf(IllegalArgumentException.class);
    }
}
