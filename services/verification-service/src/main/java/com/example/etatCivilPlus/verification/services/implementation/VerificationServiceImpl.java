package com.example.etatCivilPlus.verification.services.implementation;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.verification.enums.VerificationResult;
import com.example.etatCivilPlus.verification.enums.VerificationStatus;
import com.example.etatCivilPlus.verification.services.interfaces.VerificationService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VerificationServiceImpl implements VerificationService {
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

    public VerificationServiceImpl(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Map<String, String> verifier(String numeroNational) {
        String statut = redis.opsForValue().get(STATUS_KEY_PREFIX + numeroNational);
        VerificationResult result = VerificationStatus.REVOQUE.name().equals(statut)
                ? VerificationResult.REVOQUE
                : VerificationStatus.ACTIF.name().equals(statut)
                ? VerificationResult.AUTHENTIQUE : VerificationResult.INCONNU;
        return Map.of("resultat", result.name());
    }

    @Override
    public Map<String, String> verifierQr(String payload) {
        String numero = payload.substring(payload.lastIndexOf('/') + 1);
        return verifier(numero);
    }

    @Override
    public void projeter(BusinessEvent event) {
        if (!EventTypes.ACTE_SIGNE.equals(event.eventType())
                && !EventTypes.ACTE_REVOQUE.equals(event.eventType())) {
            return;
        }
        Object value = event.payload().get("numeroNational");
        if (!(value instanceof String numeroNational) || numeroNational.isBlank()) {
            throw new IllegalArgumentException("Event payload is missing numeroNational");
        }
        String status = EventTypes.ACTE_REVOQUE.equals(event.eventType())
                ? VerificationStatus.REVOQUE.name() : VerificationStatus.ACTIF.name();
        redis.execute(PROJECT_EVENT, List.of("verification:event:" + event.eventId(),
                STATUS_KEY_PREFIX + numeroNational), status);
    }
}
