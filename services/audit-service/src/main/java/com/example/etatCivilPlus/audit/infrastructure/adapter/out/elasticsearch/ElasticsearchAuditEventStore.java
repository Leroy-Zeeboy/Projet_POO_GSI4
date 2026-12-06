package com.example.etatCivilPlus.audit.infrastructure.adapter.out.elasticsearch;

import com.example.etatCivilPlus.audit.application.port.out.AuditEventStore;
import com.example.etatCivilPlus.audit.domain.model.AuditEvent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ElasticsearchAuditEventStore implements AuditEventStore {
    private final AuditEventRepository repository;

    public ElasticsearchAuditEventStore(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public AuditEvent save(AuditEvent event) {
        return toModel(repository.save(toDocument(event)));
    }

    @Override
    public Iterable<AuditEvent> findAll() {
        List<AuditEvent> events = new ArrayList<>();
        repository.findAll().forEach(document -> events.add(toModel(document)));
        return events;
    }

    private AuditEventDocument toDocument(AuditEvent event) {
        return new AuditEventDocument(event.eventId(), event.eventType(), event.version(),
                event.occurredAt(), event.producer(), event.payload());
    }

    private AuditEvent toModel(AuditEventDocument document) {
        return new AuditEvent(document.getEventId(), document.getEventType(), document.getVersion(),
                document.getOccurredAt(), document.getProducer(), document.getPayload());
    }
}
