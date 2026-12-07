package fr.logecampus.notification.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** EF-24 : une alerte correspond à une nouvelle annonce selon campus, type et loyer mensuel maximal. */
class AlerteTest {

    private static final Instant T0 = Instant.parse("2026-12-07T10:00:00Z");
    private static final Map<String, Object> STUDIO_SOA = Map.of("logementId", "l-1", "titre", "Studio Soa Centre",
            "campus", "SOA", "type", "STUDIO", "loyerMensuelFcfa", 30000);

    @Test
    void tous_les_criteres_renseignes_doivent_correspondre() {
        assertThat(alerte("SOA", "STUDIO", 30000L).correspond(STUDIO_SOA)).isTrue();
        assertThat(alerte("DOUALA", "STUDIO", 30000L).correspond(STUDIO_SOA)).isFalse();
        assertThat(alerte("SOA", "CHAMBRE", 30000L).correspond(STUDIO_SOA)).isFalse();
        assertThat(alerte("SOA", "STUDIO", 29999L).correspond(STUDIO_SOA)).isFalse();
    }

    @Test
    void un_critere_absent_ne_filtre_pas() {
        assertThat(alerte(null, null, 35000L).correspond(STUDIO_SOA)).isTrue();
        assertThat(alerte("SOA", null, null).correspond(STUDIO_SOA)).isTrue();
    }

    @Test
    void une_alerte_sans_aucun_critere_est_refusee() {
        assertThatThrownBy(() -> alerte(null, null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> alerte(null, null, 500L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void un_loyer_absent_ou_illisible_ne_correspond_pas_a_un_budget() {
        assertThat(alerte(null, null, 35000L).correspond(Map.of("campus", "SOA"))).isFalse();
    }

    private static Alerte alerte(String campus, String type, Long loyerMax) {
        return Alerte.creer("a-1", "e-1", campus, type, loyerMax, T0);
    }
}
