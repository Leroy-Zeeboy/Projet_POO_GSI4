package fr.logecampus.bail.api;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

/** Lecture du jeton Keycloak : l'identifiant est le « sub ». */
final class UtilisateurConnecte {

    private UtilisateurConnecte() {
    }

    static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    static boolean aLeRole(Authentication authentification, String role) {
        return authentification.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    /** Nom affiché au bailleur dans le dossier (B05), lu dans le jeton. */
    static String nom(Jwt jwt) {
        String nom = jwt.getClaimAsString("name");
        return nom != null ? nom : jwt.getClaimAsString("preferred_username");
    }
}
