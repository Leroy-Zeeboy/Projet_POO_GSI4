package fr.logecampus.notification.infrastructure.annuaire;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import fr.logecampus.notification.domaine.AnnuaireContacts;
import fr.logecampus.notification.domaine.Coordonnees;

/**
 * Annuaire Keycloak : l'identifiant d'un utilisateur est le « sub » du jeton ; e-mail et numéro sont lus
 * par l'API d'administration avec le compte de service « notification-service » (rôle view-users).
 * Le numéro n'est jamais renvoyé ni journalisé (RG-02).
 */
@Component
@ConditionalOnProperty(name = "logecampus.notification.annuaire", havingValue = "keycloak")
class AnnuaireKeycloak implements AnnuaireContacts {

    private final RestClient http = RestClient.create();
    private final String urlAdmin;
    private final String urlJeton;
    private final String clientId;
    private final String secret;
    private final String attributNumero;
    private final Clock horloge;
    private String jeton;
    private Instant expiration = Instant.EPOCH;

    AnnuaireKeycloak(@Value("${logecampus.notification.keycloak.url}") String url,
            @Value("${logecampus.notification.keycloak.royaume}") String royaume,
            @Value("${logecampus.service.client-id}") String clientId,
            @Value("${logecampus.service.client-secret}") String secret,
            @Value("${logecampus.notification.keycloak.attribut-numero}") String attributNumero,
            Clock horloge) {
        this.urlAdmin = url + "/admin/realms/" + royaume + "/users/";
        this.urlJeton = url + "/realms/" + royaume + "/protocol/openid-connect/token";
        this.clientId = clientId;
        this.secret = secret;
        this.attributNumero = attributNumero;
        this.horloge = horloge;
    }

    @Override
    public Optional<Coordonnees> coordonnees(String utilisateurId) {
        try {
            Map<?, ?> utilisateur = http.get().uri(urlAdmin + "{id}", utilisateurId)
                    .header("Authorization", "Bearer " + jeton())
                    .retrieve()
                    .body(Map.class);
            if (utilisateur == null) {
                return Optional.empty();
            }
            String email = utilisateur.get("email") instanceof String e ? e : null;
            String numero = null;
            if (utilisateur.get("attributes") instanceof Map<?, ?> attributs
                    && attributs.get(attributNumero) instanceof List<?> valeurs && !valeurs.isEmpty()) {
                numero = String.valueOf(valeurs.get(0));
            }
            return Optional.of(new Coordonnees(numero, email));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    private synchronized String jeton() {
        if (jeton != null && horloge.instant().isBefore(expiration)) {
            return jeton;
        }
        MultiValueMap<String, String> formulaire = new LinkedMultiValueMap<>();
        formulaire.add("grant_type", "client_credentials");
        formulaire.add("client_id", clientId);
        formulaire.add("client_secret", secret);
        Map<?, ?> reponse = http.post().uri(urlJeton)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formulaire)
                .retrieve()
                .body(Map.class);
        if (reponse == null || !(reponse.get("access_token") instanceof String nouveau)) {
            throw new IllegalStateException("Keycloak n'a pas renvoyé de jeton de service.");
        }
        long duree = reponse.get("expires_in") instanceof Number n ? n.longValue() : 60;
        jeton = nouveau;
        expiration = horloge.instant().plusSeconds(Math.max(0, duree - 30));
        return jeton;
    }
}
