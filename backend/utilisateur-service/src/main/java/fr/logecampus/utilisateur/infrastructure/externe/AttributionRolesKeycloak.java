package fr.logecampus.utilisateur.infrastructure.externe;

import java.net.URI;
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
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;

import fr.logecampus.commun.securite.Roles;
import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.commun.ServiceIndisponibleException;
import fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites;
import fr.logecampus.utilisateur.domaine.port.AttributionRoles;

/**
 * Annuaire Keycloak (compte de service du client utilisateur-service) : création de compte en libre-service et
 * attribution des rôles ETUDIANT_INSCRIT et BAILLEUR. Désactivé par défaut (DEV sans Keycloak) : les rôles sont alors
 * seulement journalisés, et la création de compte répond « indisponible » plutôt que de faire semblant.
 */
@Component
class AttributionRolesKeycloak implements AttributionRoles, AnnuaireIdentites {

    /** Rôle composite donné à tout nouveau compte du royaume ; il porte ETUDIANT. */
    private static final String ROLES_PAR_DEFAUT = "default-roles-logecampus";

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
        // Un bailleur n'a pas accès aux parcours étudiants (rôles exclusifs). ETUDIANT arrive aussi par le rôle
        // composite des nouveaux comptes : les deux sont retirés, sinon le bailleur resterait étudiant.
        Map<?, ?> parDefaut = role(jeton, ROLES_PAR_DEFAUT);
        client.method(org.springframework.http.HttpMethod.DELETE)
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, utilisateurId)
                .header("Authorization", jeton).contentType(MediaType.APPLICATION_JSON).body(List.of(etudiant, parDefaut))
                .retrieve().toBodilessEntity();
    }

    @Override
    public UUID creerCompte(NouveauCompte compte) {
        if (!actif) {
            throw new ServiceIndisponibleException("La création de compte est indisponible : annuaire non configuré.");
        }
        String[] noms = compte.nomComplet().split("\\s+", 2);
        Map<String, Object> utilisateur = Map.of(
                "username", compte.email(),
                "email", compte.email(),
                "firstName", noms[0],
                "lastName", noms.length > 1 ? noms[1] : noms[0],
                "enabled", true,
                // Lu par notification-service pour les SMS ; jamais renvoyé par l'API (RG-02).
                "attributes", Map.of("telephone", List.of(compte.telephone())),
                "credentials", List.of(Map.of("type", "password", "value", compte.motDePasse(), "temporary", false)));
        try {
            URI emplacement = client.post().uri("/admin/realms/{realm}/users", realm)
                    .header("Authorization", "Bearer " + jetonDeService())
                    .contentType(MediaType.APPLICATION_JSON).body(utilisateur)
                    .retrieve().toBodilessEntity().getHeaders().getLocation();
            if (emplacement == null) {
                throw new ServiceIndisponibleException("L'annuaire n'a pas renvoyé l'identifiant du compte.");
            }
            String chemin = emplacement.getPath();
            UUID id = UUID.fromString(chemin.substring(chemin.lastIndexOf('/') + 1));
            LOG.info("Compte {} créé ({})", id, compte.profil());
            return id;
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflitException("Un compte existe déjà avec cet e-mail.");
        } catch (HttpClientErrorException.BadRequest e) {
            // Politique de mot de passe du royaume (10 caractères, différent de l'identifiant).
            throw new IllegalArgumentException("Mot de passe refusé : 10 caractères au moins, différent de l'e-mail.");
        } catch (RestClientException e) {
            throw new ServiceIndisponibleException("La création de compte est momentanément indisponible.");
        }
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
