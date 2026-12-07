package fr.logecampus.utilisateur.infrastructure.externe;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import fr.logecampus.commun.securite.Roles;
import fr.logecampus.utilisateur.domaine.port.AttributionRoles;

/**
 * Attribue les rôles ETUDIANT_INSCRIT et BAILLEUR via l'API d'administration Keycloak (compte de service du client
 * utilisateur-service). Désactivé par défaut (DEV sans Keycloak) : l'attribution est alors seulement journalisée.
 */
@Component
class AttributionRolesKeycloak implements AttributionRoles {

    private static final Logger LOG = LoggerFactory.getLogger(AttributionRolesKeycloak.class);

    private final boolean actif;
    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final RestClient client;

    AttributionRolesKeycloak(@Value("${logecampus.keycloak.admin.actif:false}") boolean actif,
            @Value("${logecampus.keycloak.admin.url:http://localhost:8180}") String url,
            @Value("${logecampus.keycloak.admin.realm:logecampus}") String realm,
            @Value("${logecampus.keycloak.admin.client-id:utilisateur-service}") String clientId,
            @Value("${logecampus.keycloak.admin.client-secret:}") String clientSecret) {
        this.actif = actif;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.client = RestClient.builder().baseUrl(url).build();
    }

    @Override
    public void attribuerEtudiantInscrit(UUID etudiantId) {
        if (!actif) {
            LOG.info("[simulation] Rôle {} attribué à {}", Roles.ETUDIANT_INSCRIT, etudiantId);
            return;
        }
        String jeton = "Bearer " + jetonDeService();
        Map<?, ?> role = client.get().uri("/admin/realms/{realm}/roles/{role}", realm, Roles.ETUDIANT_INSCRIT)
                .header("Authorization", jeton).retrieve().body(Map.class);
        client.post().uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, etudiantId)
                .header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON).body(List.of(role))
                .retrieve().toBodilessEntity();
    }

    @Override
    public void devenirBailleur(UUID utilisateurId) {
        if (!actif) {
            LOG.info("[simulation] Rôle {} attribué à {} (rôle {} retiré)", Roles.BAILLEUR, utilisateurId, Roles.ETUDIANT);
            return;
        }
        String jeton = "Bearer " + jetonDeService();
        Map<?, ?> bailleur = role(jeton, Roles.BAILLEUR);
        Map<?, ?> etudiant = role(jeton, Roles.ETUDIANT);
        client.post().uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, utilisateurId)
                .header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON).body(List.of(bailleur))
                .retrieve().toBodilessEntity();
        // Un bailleur n'a pas accès aux parcours étudiants (rôles exclusifs).
        client.method(org.springframework.http.HttpMethod.DELETE)
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, utilisateurId)
                .header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON).body(List.of(etudiant))
                .retrieve().toBodilessEntity();
    }

    private Map<?, ?> role(String jeton, String nom) {
        return client.get().uri("/admin/realms/{realm}/roles/{role}", realm, nom)
                .header("Authorization", jeton).retrieve().body(Map.class);
    }

    private String jetonDeService() {
        MultiValueMap<String, String> formulaire = new LinkedMultiValueMap<>();
        formulaire.add("grant_type", "client_credentials");
        formulaire.add("client_id", clientId);
        formulaire.add("client_secret", clientSecret);
        Map<?, ?> reponse = client.post().uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(formulaire).retrieve().body(Map.class);
        return String.valueOf(reponse.get("access_token"));
    }
}
