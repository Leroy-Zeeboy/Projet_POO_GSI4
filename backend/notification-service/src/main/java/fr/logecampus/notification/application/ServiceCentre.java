package fr.logecampus.notification.application;

import java.util.List;

import org.springframework.stereotype.Service;

import fr.logecampus.notification.domaine.AppareilsPush;
import fr.logecampus.notification.domaine.CentreNotifications;
import fr.logecampus.notification.domaine.DepotPreferences;
import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.Preferences;

/** Centre de notifications, préférences et appareils de l'utilisateur connecté (EF-63, E16). */
@Service
public class ServiceCentre {

    /** Le centre affiche les 100 dernières notifications. */
    private static final int LIMITE = 100;

    private final CentreNotifications centre;
    private final DepotPreferences preferences;
    private final AppareilsPush appareils;

    public ServiceCentre(CentreNotifications centre, DepotPreferences preferences, AppareilsPush appareils) {
        this.centre = centre;
        this.preferences = preferences;
        this.appareils = appareils;
    }

    public List<Notification> lister(String utilisateurId) {
        return centre.lister(utilisateurId, LIMITE);
    }

    public boolean marquerLue(String utilisateurId, String notificationId) {
        return centre.marquerLue(utilisateurId, notificationId);
    }

    public void toutMarquerLu(String utilisateurId) {
        centre.toutMarquerLu(utilisateurId);
    }

    public Preferences preferences(String utilisateurId) {
        return preferences.lire(utilisateurId);
    }

    public Preferences modifierPreferences(String utilisateurId, Preferences nouvelles) {
        preferences.enregistrer(utilisateurId, nouvelles);
        return nouvelles;
    }

    public void enregistrerAppareil(String utilisateurId, String jeton) {
        appareils.enregistrer(utilisateurId, jeton);
    }
}
