package fr.logecampus.notification.domaine;

import java.util.Optional;

/** Lecture des coordonnées d'un utilisateur au moment de l'envoi (identifiant = sub Keycloak). */
public interface AnnuaireContacts {

    Optional<Coordonnees> coordonnees(String utilisateurId);
}
