package com.example.etatCivilPlus.audit.application.port.in;

public interface RecordAuditEvent {
    void enregistrerEvenement(AuditEventInput event);
}
