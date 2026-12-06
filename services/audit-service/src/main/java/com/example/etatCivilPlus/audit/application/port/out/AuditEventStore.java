package com.example.etatCivilPlus.audit.application.port.out;

import com.example.etatCivilPlus.audit.domain.model.AuditEvent;

public interface AuditEventStore {
    AuditEvent save(AuditEvent event);
    Iterable<AuditEvent> findAll();
}
