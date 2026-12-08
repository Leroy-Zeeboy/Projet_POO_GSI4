package fr.logecampus.notification.infrastructure.redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.notification.domaine.Alerte;
import fr.logecampus.notification.domaine.DepotAlertes;

/** Alertes (EF-24) : un hachage Redis id → alerte JSON, et l'ensemble des identifiants de chaque étudiant. */
@Component
class AlertesRedis implements DepotAlertes {

    private static final String TOUTES = "notification:alertes";

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    AlertesRedis(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    @Override
    public void enregistrer(Alerte alerte) {
        try {
            redis.opsForHash().put(TOUTES, alerte.id(), json.writeValueAsString(alerte));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Alerte illisible", e);
        }
        redis.opsForSet().add(cle(alerte.etudiantId()), alerte.id());
    }

    @Override
    public List<Alerte> deLEtudiant(String etudiantId) {
        var ids = redis.opsForSet().members(cle(etudiantId));
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return redis.opsForHash().multiGet(TOUTES, new ArrayList<>(ids)).stream().filter(Objects::nonNull)
                .map(v -> lire((String) v)).sorted((a, b) -> a.creeLe().compareTo(b.creeLe())).toList();
    }

    @Override
    public boolean supprimer(String etudiantId, String alerteId) {
        Long retire = redis.opsForSet().remove(cle(etudiantId), alerteId);
        if (retire == null || retire == 0) {
            return false;
        }
        redis.opsForHash().delete(TOUTES, alerteId);
        return true;
    }

    @Override
    public List<Alerte> toutes() {
        Map<Object, Object> valeurs = redis.opsForHash().entries(TOUTES);
        return valeurs.values().stream().map(v -> lire((String) v)).toList();
    }

    private Alerte lire(String valeur) {
        try {
            return json.readValue(valeur, Alerte.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Alerte illisible", e);
        }
    }

    private static String cle(String etudiantId) {
        return "notification:alertes:" + etudiantId;
    }
}
