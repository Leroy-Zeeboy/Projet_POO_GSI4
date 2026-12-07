package fr.logecampus.notification.domaine;

import java.util.Set;

/** Notifications push vers les appareils enregistrés (simulées en DEV et TEST). */
public interface ServicePush {

    void envoyer(Set<String> jetons, String titre, String texte);
}
