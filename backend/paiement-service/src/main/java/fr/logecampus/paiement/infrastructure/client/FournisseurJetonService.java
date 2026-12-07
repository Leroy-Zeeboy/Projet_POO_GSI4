package fr.logecampus.paiement.infrastructure.client;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Jeton des appels internes (rôle SERVICE), indispensable pour lire les coordonnées de retrait (RG-10) :
 * un retrait est demandé par le bailleur, dont le jeton relayé serait refusé.
 * Avec un client confidentiel Keycloak configuré, obtient un jeton « client credentials » mis en cache
 * jusqu'à son expiration ; sinon relaie le jeton de l'utilisateur courant (DEV sans compte de service).
 */
@Component
class FournisseurJetonService {

    private final String urlJeton;
    private final String clientId;
    private final String secret;
    private final Clock horloge;
    private final RestClient http = RestClient.create();
    private String jetonCache;
    private Instant expiration = Instant.EPOCH;

    FournisseurJetonService(
            @Value("${logecampus.service.url-jeton}") String urlJeton,
            @Value("${logecampus.service.client-id:}") String clientId,
            @Value("${logecampus.service.client-secret:}") String secret,
            Clock horloge) {
        this.urlJeton = urlJeton;
        this.clientId = clientId;
        this.secret = secret;
        this.horloge = horloge;
    }

    Optional<String> jeton() {
        if (!clientId.isBlank() && !secret.isBlank()) {
            return Optional.of(jetonDeService());
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt) {
            return Optional.of(jwt.getToken().getTokenValue());
        }
        return Optional.empty();
    }

    private synchronized String jetonDeService() {
        if (jetonCache != null && horloge.instant().isBefore(expiration)) {
            return jetonCache;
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
        if (reponse == null || !(reponse.get("access_token") instanceof String jeton)) {
            throw new IllegalStateException("Keycloak n'a pas renvoyé de jeton de service.");
        }
        long duree = reponse.get("expires_in") instanceof Number n ? n.longValue() : 60;
        jetonCache = jeton;
        // Marge de 30 s pour ne jamais envoyer un jeton sur le point d'expirer.
        expiration = horloge.instant().plusSeconds(Math.max(0, duree - 30));
        return jetonCache;
    }
}
