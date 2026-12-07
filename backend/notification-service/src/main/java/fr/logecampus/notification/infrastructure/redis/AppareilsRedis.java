package fr.logecampus.notification.infrastructure.redis;

import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.AppareilsPush;

/** Jetons push des appareils de chaque utilisateur (ensemble Redis). */
@Component
class AppareilsRedis implements AppareilsPush {

    private final StringRedisTemplate redis;

    AppareilsRedis(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void enregistrer(String utilisateurId, String jeton) {
        redis.opsForSet().add(cle(utilisateurId), jeton);
    }

    @Override
    public Set<String> jetons(String utilisateurId) {
        Set<String> jetons = redis.opsForSet().members(cle(utilisateurId));
        return jetons == null ? Set.of() : jetons;
    }

    private static String cle(String utilisateurId) {
        return "notification:appareils:" + utilisateurId;
    }
}
