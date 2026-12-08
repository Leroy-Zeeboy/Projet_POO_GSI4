package fr.logecampus.notification.domaine;

import java.util.List;

/** Alertes des étudiants sur les nouvelles annonces (EF-24). */
public interface DepotAlertes {

    void enregistrer(Alerte alerte);

    List<Alerte> deLEtudiant(String etudiantId);

    /** Faux si l'alerte n'existe pas ou appartient à un autre étudiant. */
    boolean supprimer(String etudiantId, String alerteId);

    List<Alerte> toutes();
}
