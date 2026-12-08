package fr.logecampus.notification.infrastructure.redis;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.EvenementsTraites;

/** Équivalent Redis de la table evenement_traite : une clé par eventId, conservée un temps configurable. */
@Component
class EvenementsTraitesRedis implements EvenementsTraites {

    private final StringRedisTemplate redis;
    private final Duration conservation;

    EvenementsTraitesRedis(StringRedisTemplate redis,
            @Value("${logecampus.notification.conservation-evenements-traites}") Duration conservation) {
        this.redis = redis;
        this.conservation = conservation;
    }

    @Override
    public boolean dejaTraite(String eventId) {
        return Boolean.TRUE.equals(redis.hasKey(cle(eventId)));
    }

    @Override
    public void marquer(String eventId) {
        redis.opsForValue().set(cle(eventId), "1", conservation);
    }

    private static String cle(String eventId) {
        return "notification:evenement-traite:" + eventId;
    }
}
