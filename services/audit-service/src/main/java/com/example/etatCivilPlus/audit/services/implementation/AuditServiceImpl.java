package com.example.etatCivilPlus.audit.services.implementation;

import com.example.etatCivilPlus.audit.enums.AuditAction;
import com.example.etatCivilPlus.audit.messaging.AuditEventDocument;
import com.example.etatCivilPlus.audit.repository.AuditEventRepository;
import com.example.etatCivilPlus.audit.services.interfaces.AuditService;
import com.example.etatCivilPlus.events.BusinessEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuditServiceImpl implements AuditService {
    private final AuditEventRepository repository;

    public AuditServiceImpl(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public Map<String, Object> enregistrer(Map<String, Object> evenement) {
        Map<String, Object> payload = new LinkedHashMap<>(evenement);
        payload.putIfAbsent("date", Instant.now().toString());
        payload.putIfAbsent("action", AuditAction.CREATION.name());
        repository.save(new AuditEventDocument(UUID.randomUUID().toString(), "audit.api.event",
                1, Instant.now(), "audit-service", payload));
        return payload;
    }

    @Override
    public List<Map<String, Object>> rechercher(String region, String typeActe, String periode) {
        List<Map<String, Object>> results = new ArrayList<>();
        for (AuditEventDocument event : repository.findAll()) {
            Map<String, Object> payload = event.getPayload();
            if (payload == null
                    || region != null && !region.equals(payload.get("region"))
                    || typeActe != null && !typeActe.equals(payload.get("typeActe"))) {
                continue;
            }
            String date = payload.containsKey("date")
                    ? String.valueOf(payload.get("date")) : event.getOccurredAt().toString();
            if (periode != null && !date.startsWith(periode)) continue;
            Map<String, Object> result = new LinkedHashMap<>(payload);
            result.putIfAbsent("date", date);
            results.add(result);
        }
        return results;
    }

    @Override
    public Map<String, Object> statistiques() {
        long total = 0;
        long creations = 0;
        long signatures = 0;
        long revocations = 0;
        for (AuditEventDocument event : repository.findAll()) {
            total++;
            Object action = event.getPayload() == null ? null : event.getPayload().get("action");
            if (AuditAction.CREATION.name().equals(action)) creations++;
            if (AuditAction.SIGNATURE.name().equals(action)) signatures++;
            if (AuditAction.REVOCATION.name().equals(action)) revocations++;
        }
        return Map.of("evenements", total, "creations", creations,
                "signatures", signatures, "revocations", revocations);
    }

    @Override
    public void enregistrerEvenement(BusinessEvent event) {
        repository.save(new AuditEventDocument(event.eventId().toString(), event.eventType(),
                event.version(), event.occurredAt(), event.producer(), event.payload()));
    }
}
