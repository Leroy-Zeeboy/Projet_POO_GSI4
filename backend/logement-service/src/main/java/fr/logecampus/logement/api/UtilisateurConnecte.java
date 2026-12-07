package fr.logecampus.logement.api;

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
}
