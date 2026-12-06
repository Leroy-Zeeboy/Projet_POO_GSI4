package com.example.etatCivilPlus.verification.infrastructure.adapter.out.redis;

import com.example.etatCivilPlus.verification.application.port.out.VerificationStatusStore;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RedisVerificationStatusStore implements VerificationStatusStore {
    private static final String STATUS_KEY_PREFIX = "acte:verification:";
    private static final DefaultRedisScript<Long> PROJECT_EVENT = new DefaultRedisScript<>("""
            if redis.call('EXISTS', KEYS[1]) == 1 then
                return 0
            end
            redis.call('SET', KEYS[1], '1')
            redis.call('SET', KEYS[2], ARGV[1])
            return 1
            """, Long.class);

    private final StringRedisTemplate redis;

    public RedisVerificationStatusStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public String findStatus(String numeroNational) {
        return redis.opsForValue().get(STATUS_KEY_PREFIX + numeroNational);
    }

    @Override
    public boolean projectStatus(UUID eventId, String numeroNational, String status) {
        Long result = redis.execute(PROJECT_EVENT, List.of("verification:event:" + eventId,
                STATUS_KEY_PREFIX + numeroNational), status);
        return Long.valueOf(1).equals(result);
    }
}
