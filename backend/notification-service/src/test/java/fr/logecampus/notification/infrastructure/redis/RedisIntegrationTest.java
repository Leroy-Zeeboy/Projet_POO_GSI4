package fr.logecampus.notification.infrastructure.redis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.Preferences;
import fr.logecampus.notification.domaine.TypeNotification;

/** Centre, préférences, idempotence et appareils sur un Redis réel (Testcontainers). */
@SpringBootTest(classes = {CentreRedis.class, PreferencesRedis.class, EvenementsTraitesRedis.class,
        AppareilsRedis.class, AlertesRedis.class}, properties = "logecampus.notification.conservation-evenements-traites=P1D")
@ImportAutoConfiguration({RedisAutoConfiguration.class, JacksonAutoConfiguration.class})
@Testcontainers
class RedisIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @DynamicPropertySource
    static void redis(DynamicPropertyRegistry registre) {
        registre.add("spring.data.redis.host", redis::getHost);
        registre.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    CentreRedis centre;
    @Autowired
    PreferencesRedis preferences;
    @Autowired
    EvenementsTraitesRedis traites;
    @Autowired
    AppareilsRedis appareils;
    @Autowired
    AlertesRedis alertes;

    private static Notification notification(String id, String destinataire, int minutes) {
        return new Notification(id, destinataire, TypeNotification.PAIEMENT, "Paiement confirmé", "Texte",
                Instant.parse("2026-12-03T10:00:00Z").plus(Duration.ofMinutes(minutes)), false);
    }

    @Test
    void centre_trie_sans_doublon_et_lecture() {
        centre.ajouter(notification("n-1", "u-1", 0));
        centre.ajouter(notification("n-2", "u-1", 5));
        centre.ajouter(notification("n-1", "u-1", 0));
        centre.ajouter(notification("n-3", "u-2", 1));

        assertThat(centre.lister("u-1", 100)).extracting(Notification::id).containsExactly("n-2", "n-1");
        assertThat(centre.marquerLue("u-1", "n-1")).isTrue();
        assertThat(centre.marquerLue("u-1", "n-3")).isFalse();
        assertThat(centre.lister("u-1", 100)).filteredOn(Notification::lue).extracting(Notification::id)
                .containsExactly("n-1");
        centre.toutMarquerLu("u-1");
        assertThat(centre.lister("u-1", 100)).allMatch(Notification::lue);
        assertThat(centre.lister("u-2", 100)).noneMatch(Notification::lue);
    }

    @Test
    void preferences_aller_retour() {
        preferences.enregistrer("u-9", new Preferences(Map.of(TypeNotification.VISITE, Set.of(Canal.PUSH),
                TypeNotification.CITE, Set.of())));

        Preferences relues = preferences.lire("u-9");
        assertThat(relues.canauxPour(TypeNotification.VISITE)).containsExactly(Canal.PUSH);
        assertThat(relues.canauxPour(TypeNotification.CITE)).isEmpty();
        assertThat(relues.canauxPour(TypeNotification.LOYER)).hasSize(3);
        assertThat(preferences.lire("inconnu").canauxPour(TypeNotification.LOYER)).hasSize(3);
    }

    @Test
    void evenements_traites_et_appareils() {
        assertThat(traites.dejaTraite("ev-x")).isFalse();
        traites.marquer("ev-x");
        assertThat(traites.dejaTraite("ev-x")).isTrue();

        appareils.enregistrer("u-5", "ExponentPushToken[abc]");
        appareils.enregistrer("u-5", "ExponentPushToken[abc]");
        assertThat(appareils.jetons("u-5")).containsExactly("ExponentPushToken[abc]");
    }

    @Test
    void alertes_par_etudiant_et_suppression_par_leur_auteur_seulement() {
        Instant t0 = Instant.parse("2026-12-07T10:00:00Z");
        alertes.enregistrer(fr.logecampus.notification.domaine.Alerte.creer("al-1", "e-1", "SOA", null, 30000L, t0));
        alertes.enregistrer(fr.logecampus.notification.domaine.Alerte.creer("al-2", "e-1", null, "STUDIO", null,
                t0.plusSeconds(60)));
        alertes.enregistrer(fr.logecampus.notification.domaine.Alerte.creer("al-3", "e-2", "DOUALA", null, null, t0));

        assertThat(alertes.deLEtudiant("e-1")).extracting(fr.logecampus.notification.domaine.Alerte::id)
                .containsExactly("al-1", "al-2");
        assertThat(alertes.deLEtudiant("e-1").get(0).loyerMaxFcfa()).isEqualTo(30000L);
        assertThat(alertes.supprimer("e-2", "al-1")).isFalse();
        assertThat(alertes.supprimer("e-1", "al-1")).isTrue();
        assertThat(alertes.toutes()).extracting(fr.logecampus.notification.domaine.Alerte::id)
                .containsExactlyInAnyOrder("al-2", "al-3");
    }
}
