package fr.logecampus.notification.infrastructure.redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.notification.domaine.CentreNotifications;
import fr.logecampus.notification.domaine.Notification;

/**
 * Centre de notifications dans Redis : un hash (id → JSON) et un ensemble trié par date par utilisateur.
 * Seules les 200 dernières notifications sont conservées.
 */
@Component
class CentreRedis implements CentreNotifications {

    private static final int CONSERVEES = 200;

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    CentreRedis(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    @Override
    public void ajouter(Notification n) {
        Boolean nouvelle = redis.opsForHash().putIfAbsent(contenu(n.destinataireId()), n.id(), ecrire(n));
        if (Boolean.TRUE.equals(nouvelle)) {
            redis.opsForZSet().add(ordre(n.destinataireId()), n.id(), n.date().toEpochMilli());
            elaguer(n.destinataireId());
        }
    }

    @Override
    public List<Notification> lister(String destinataireId, int limite) {
        Set<String> ids = redis.opsForZSet().reverseRange(ordre(destinataireId), 0, limite - 1L);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Object> valeurs = redis.opsForHash().multiGet(contenu(destinataireId), new ArrayList<>(ids));
        return valeurs.stream().filter(Objects::nonNull).map(v -> lire((String) v)).toList();
    }

    @Override
    public boolean marquerLue(String destinataireId, String notificationId) {
        Object valeur = redis.opsForHash().get(contenu(destinataireId), notificationId);
        if (valeur == null) {
            return false;
        }
        redis.opsForHash().put(contenu(destinataireId), notificationId, ecrire(lire((String) valeur).marquerLue()));
        return true;
    }

    @Override
    public void toutMarquerLu(String destinataireId) {
        redis.opsForHash().entries(contenu(destinataireId)).forEach((id, valeur) -> {
            Notification n = lire((String) valeur);
            if (!n.lue()) {
                redis.opsForHash().put(contenu(destinataireId), id, ecrire(n.marquerLue()));
            }
        });
    }

    private void elaguer(String destinataireId) {
        Long total = redis.opsForZSet().zCard(ordre(destinataireId));
        if (total == null || total <= CONSERVEES) {
            return;
        }
        Set<String> anciennes = redis.opsForZSet().range(ordre(destinataireId), 0, total - CONSERVEES - 1);
        if (anciennes != null && !anciennes.isEmpty()) {
            redis.opsForZSet().remove(ordre(destinataireId), anciennes.toArray());
            redis.opsForHash().delete(contenu(destinataireId), anciennes.toArray());
        }
    }

    private static String contenu(String destinataireId) {
        return "notification:centre:" + destinataireId + ":contenu";
    }

    private static String ordre(String destinataireId) {
        return "notification:centre:" + destinataireId + ":ordre";
    }

    private String ecrire(Notification n) {
        try {
            return json.writeValueAsString(n);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private Notification lire(String valeur) {
        try {
            return json.readValue(valeur, Notification.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
