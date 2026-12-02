package cm.voyagecam.trajet.infrastructure.redis;

import cm.voyagecam.trajet.domain.port.SiegeLockPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.UUID;

@Component
public class RedisSiegeLockAdapter implements SiegeLockPort {
    private final StringRedisTemplate redis;

    public RedisSiegeLockAdapter(StringRedisTemplate redis) { this.redis = redis; }

    private String cle(UUID departId, int numeroSiege) {
        return "lock:depart:" + departId + ":siege:" + numeroSiege;
    }

    @Override
    public boolean tenterBlocage(UUID departId, int numeroSiege, UUID reservationId, Duration ttl) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(cle(departId, numeroSiege), reservationId.toString(), ttl));
    }

    @Override
    public void libererBlocage(UUID departId, int numeroSiege) {
        redis.delete(cle(departId, numeroSiege));
    }
}
