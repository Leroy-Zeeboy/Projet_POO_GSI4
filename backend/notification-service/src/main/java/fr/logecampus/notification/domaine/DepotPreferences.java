package fr.logecampus.notification.domaine;

/** Préférences de notification par utilisateur (EF-63). */
public interface DepotPreferences {

    Preferences lire(String utilisateurId);

    void enregistrer(String utilisateurId, Preferences preferences);
}
