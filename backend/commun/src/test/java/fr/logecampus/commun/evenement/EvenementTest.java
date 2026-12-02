package fr.logecampus.commun.evenement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

class EvenementTest {

    @Test
    void un_nouvel_evenement_a_un_identifiant_et_une_date() {
        Evenement<Map<String, Object>> e = Evenement.nouveau(Topics.BAILLEUR_VALIDE, 1, Map.of("bailleurId", "b-1"));
        assertThat(e.eventId()).isNotNull();
        assertThat(e.occurredAt()).isNotNull();
        assertThat(e.type()).isEqualTo("bailleur.valide");
    }

    @Test
    void la_version_commence_a_un() {
        assertThatThrownBy(() -> Evenement.nouveau(Topics.BAILLEUR_VALIDE, 0, Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
