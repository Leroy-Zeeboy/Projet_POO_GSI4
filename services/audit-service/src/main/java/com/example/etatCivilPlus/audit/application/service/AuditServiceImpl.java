package com.example.etatCivilPlus.audit.application.service;

import com.example.etatCivilPlus.audit.enums.AuditAction;
import com.example.etatCivilPlus.audit.application.port.out.AuditEventStore;
import com.example.etatCivilPlus.audit.application.port.in.AuditEventInput;
import com.example.etatCivilPlus.audit.domain.model.AuditEvent;
import com.example.etatCivilPlus.audit.application.port.in.AuditService;
import com.example.etatCivilPlus.audit.application.port.in.RecordAuditEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuditServiceImpl implements AuditService, RecordAuditEvent {
    private final AuditEventStore repository;

    public AuditServiceImpl(AuditEventStore repository) {
        this.repository = repository;
    }

    @Override
    public Map<String, Object> enregistrer(Map<String, Object> evenement) {
        Map<String, Object> payload = new LinkedHashMap<>(evenement);
        payload.putIfAbsent("date", Instant.now().toString());
        payload.putIfAbsent("action", AuditAction.CREATION.name());
        repository.save(new AuditEvent(UUID.randomUUID().toString(), "audit.api.event",
                1, Instant.now(), "audit-service", payload));
        return payload;
    }

    @Override
    public List<Map<String, Object>> rechercher(String region, String typeActe, String periode) {
        List<Map<String, Object>> results = new ArrayList<>();
        for (AuditEvent event : repository.findAll()) {
            Map<String, Object> payload = event.payload();
            if (payload == null
                    || region != null && !region.equals(payload.get("region"))
                    || typeActe != null && !typeActe.equals(payload.get("typeActe"))) {
                continue;
            }
            String date = payload.containsKey("date")
                    ? String.valueOf(payload.get("date")) : event.occurredAt().toString();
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
        for (AuditEvent event : repository.findAll()) {
            total++;
            Object action = event.payload() == null ? null : event.payload().get("action");
            if (AuditAction.CREATION.name().equals(action)) creations++;
            if (AuditAction.SIGNATURE.name().equals(action)) signatures++;
            if (AuditAction.REVOCATION.name().equals(action)) revocations++;
        }
        return Map.of("evenements", total, "creations", creations,
                "signatures", signatures, "revocations", revocations);
    }

    @Override
    public void enregistrerEvenement(AuditEventInput event) {
        repository.save(new AuditEvent(event.eventId(), event.eventType(),
                event.version(), event.occurredAt(), event.producer(), event.payload()));
    }
}
