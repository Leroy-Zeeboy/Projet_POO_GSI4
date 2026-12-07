package fr.logecampus.notification.domaine;

import java.util.Set;

/** Jetons push des appareils de chaque utilisateur. */
public interface AppareilsPush {

    void enregistrer(String utilisateurId, String jeton);

    Set<String> jetons(String utilisateurId);
}
