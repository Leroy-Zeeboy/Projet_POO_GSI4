package fr.logecampus.notification.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class MasquageEtPreferencesTest {

    @Test
    void un_numero_n_apparait_jamais_en_clair() {
        assertThat(Masquage.numero("+237 6 99 12 34 56")).isEqualTo("**********56");
        assertThat(new Coordonnees("+237699123456", "awa@exemple.cm").toString())
                .doesNotContain("699123456").doesNotContain("awa@").contains("a***@exemple.cm");
    }

    @Test
    void par_defaut_tous_les_canaux_sont_actifs() {
        assertThat(Preferences.parDefaut().canauxPour(TypeNotification.PAIEMENT))
                .containsExactlyInAnyOrder(Canal.SMS, Canal.EMAIL, Canal.PUSH);
    }

    @Test
    void un_type_regle_ne_garde_que_ses_canaux() {
        Preferences p = new Preferences(Map.of(TypeNotification.VISITE, Set.of(Canal.PUSH),
                TypeNotification.CITE, Set.of()));

        assertThat(p.canauxPour(TypeNotification.VISITE)).containsExactly(Canal.PUSH);
        assertThat(p.canauxPour(TypeNotification.CITE)).isEmpty();
        assertThat(p.canauxPour(TypeNotification.BAIL)).hasSize(3);
    }
}
