package fr.logecampus.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import fr.logecampus.notification.domaine.Alerte;
import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.CentreNotifications;
import fr.logecampus.notification.domaine.DepotAlertes;
import fr.logecampus.notification.domaine.DepotPreferences;
import fr.logecampus.notification.domaine.EvenementsTraites;
import fr.logecampus.notification.domaine.MessageAEnvoyer;
import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.Preferences;
import fr.logecampus.notification.domaine.TypeNotification;

/** Abonnement aux événements : idempotence sur eventId, centre toujours alimenté, préférences respectées. */
class TraitementEvenementsTest {

    private final Set<String> traites = new HashSet<>();
    private final Map<String, Notification> centre = new HashMap<>();
    private final Map<String, Preferences> preferences = new HashMap<>();
    private final List<MessageAEnvoyer> file = new ArrayList<>();
    private final List<Alerte> alertes = new ArrayList<>();

    private final TraitementEvenements traitement = new TraitementEvenements(
            new EvenementsTraites() {
                @Override
                public boolean dejaTraite(String eventId) {
                    return traites.contains(eventId);
                }

                @Override
                public void marquer(String eventId) {
                    traites.add(eventId);
                }
            },
            new CentreNotifications() {
                @Override
                public void ajouter(Notification n) {
                    centre.putIfAbsent(n.id(), n);
                }

                @Override
                public List<Notification> lister(String d, int limite) {
                    return List.copyOf(centre.values());
                }

                @Override
                public boolean marquerLue(String d, String id) {
                    return false;
                }

                @Override
                public void toutMarquerLu(String d) {
                    // sans objet ici
                }
            },
            new DepotPreferences() {
                @Override
                public Preferences lire(String u) {
                    return preferences.getOrDefault(u, Preferences.parDefaut());
                }

                @Override
                public void enregistrer(String u, Preferences p) {
                    preferences.put(u, p);
                }
            },
            file::add,
            new DepotAlertes() {
                @Override
                public void enregistrer(Alerte alerte) {
                    alertes.add(alerte);
                }

                @Override
                public List<Alerte> deLEtudiant(String etudiantId) {
                    return alertes.stream().filter(a -> a.etudiantId().equals(etudiantId)).toList();
                }

                @Override
                public boolean supprimer(String etudiantId, String alerteId) {
                    return alertes.removeIf(a -> a.id().equals(alerteId) && a.etudiantId().equals(etudiantId));
                }

                @Override
                public List<Alerte> toutes() {
                    return List.copyOf(alertes);
                }
            },
            Clock.fixed(Instant.parse("2026-12-03T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void un_evenement_donne_une_notification_et_une_tache_par_canal() {
        traitement.traiter("ev-1", "bailleur.valide", Map.of("bailleurId", "b-1"));

        assertThat(centre).hasSize(1);
        assertThat(file).extracting(MessageAEnvoyer::canal)
                .containsExactlyInAnyOrder(Canal.SMS, Canal.EMAIL, Canal.PUSH);
        assertThat(file).allMatch(m -> m.destinataireId().equals("b-1"));
    }

    @Test
    void un_eventId_deja_traite_est_ignore() {
        traitement.traiter("ev-1", "bailleur.valide", Map.of("bailleurId", "b-1"));
        traitement.traiter("ev-1", "bailleur.valide", Map.of("bailleurId", "b-1"));

        assertThat(centre).hasSize(1);
        assertThat(file).hasSize(3);
    }

    @Test
    void les_preferences_limitent_les_canaux_mais_pas_le_centre() {
        preferences.put("e-1", new Preferences(Map.of(TypeNotification.VISITE, Set.of())));

        traitement.traiter("ev-2", "visite.decidee", Map.of("etudiantId", "e-1", "decision", "CONFIRMEE"));

        assertThat(centre).hasSize(1);
        assertThat(file).isEmpty();
    }

    @Test
    void sans_destinataire_l_evenement_est_tout_de_meme_marque_traite() {
        traitement.traiter("ev-3", "visite.decidee", Map.of("visiteId", "v", "decision", "CONFIRMEE"));

        assertThat(centre).isEmpty();
        assertThat(traites).contains("ev-3");
    }

    @Test
    void une_annonce_publiee_previent_les_etudiants_dont_l_alerte_correspond() {
        Instant t0 = Instant.parse("2026-12-03T09:00:00Z");
        alertes.add(Alerte.creer("a-1", "e-1", "SOA", null, 35000L, t0));
        alertes.add(Alerte.creer("a-2", "e-1", "SOA", "STUDIO", null, t0));
        alertes.add(Alerte.creer("a-3", "e-2", "DOUALA", null, null, t0));

        traitement.traiter("ev-4", "annonce.publiee", Map.of("logementId", "l-1", "titre", "Studio Soa Centre",
                "campus", "SOA", "type", "STUDIO", "loyerMensuelFcfa", 30000));

        // EF-24 : une seule notification par étudiant, même si plusieurs de ses alertes correspondent.
        assertThat(centre.values()).singleElement().satisfies(n -> {
            assertThat(n.destinataireId()).isEqualTo("e-1");
            assertThat(n.type()).isEqualTo(TypeNotification.ALERTE);
            assertThat(n.message()).contains("Studio Soa Centre").contains("30 000 FCFA");
        });
    }
}
