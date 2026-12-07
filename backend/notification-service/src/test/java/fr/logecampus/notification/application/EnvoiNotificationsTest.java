package fr.logecampus.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import fr.logecampus.notification.domaine.AppareilsPush;
import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.Coordonnees;
import fr.logecampus.notification.domaine.MessageAEnvoyer;

class EnvoiNotificationsTest {

    private final List<String> envois = new ArrayList<>();

    private EnvoiNotifications envoi(Optional<Coordonnees> coordonnees, Set<String> jetons) {
        AppareilsPush appareils = new AppareilsPush() {
            @Override
            public void enregistrer(String u, String j) {
                // sans objet
            }

            @Override
            public Set<String> jetons(String u) {
                return jetons;
            }
        };
        return new EnvoiNotifications(id -> coordonnees, appareils,
                (numero, texte) -> envois.add("SMS:" + numero),
                (adresse, sujet, texte) -> envois.add("EMAIL:" + adresse + ":" + sujet),
                (j, titre, texte) -> envois.add("PUSH:" + j.size()));
    }

    private static MessageAEnvoyer message(Canal canal) {
        return new MessageAEnvoyer("n-1", "u-1", canal, "Compte validé", "Votre compte est validé.");
    }

    @Test
    void chaque_canal_utilise_sa_coordonnee() {
        EnvoiNotifications e = envoi(Optional.of(new Coordonnees("+237699000011", "u@exemple.cm")), Set.of("jeton"));

        e.envoyer(message(Canal.SMS));
        e.envoyer(message(Canal.EMAIL));
        e.envoyer(message(Canal.PUSH));

        assertThat(envois).containsExactly("SMS:+237699000011", "EMAIL:u@exemple.cm:LogeCampus — Compte validé",
                "PUSH:1");
    }

    @Test
    void sans_coordonnee_le_canal_est_ignore_sans_erreur() {
        EnvoiNotifications e = envoi(Optional.of(new Coordonnees(null, null)), Set.of());

        e.envoyer(message(Canal.SMS));
        e.envoyer(message(Canal.EMAIL));
        e.envoyer(message(Canal.PUSH));

        assertThat(envois).isEmpty();
    }

    @Test
    void une_panne_d_envoi_remonte_pour_etre_reessayee() {
        EnvoiNotifications e = new EnvoiNotifications(id -> Optional.of(new Coordonnees("1", "a@b.c")),
                null, (n, t) -> {
                    throw new IllegalStateException("passerelle SMS indisponible");
                }, null, null);

        assertThatThrownBy(() -> e.envoyer(message(Canal.SMS))).isInstanceOf(IllegalStateException.class);
    }
}
