package fr.logecampus.utilisateur.api;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;

/** Lecture du jeton Keycloak : l'identifiant est le « sub ». */
final class UtilisateurConnecte {

    private UtilisateurConnecte() {
    }

    static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    static String nom(Jwt jwt) {
        String nom = jwt.getClaimAsString("name");
        return nom != null ? nom : jwt.getClaimAsString("preferred_username");
    }
}
