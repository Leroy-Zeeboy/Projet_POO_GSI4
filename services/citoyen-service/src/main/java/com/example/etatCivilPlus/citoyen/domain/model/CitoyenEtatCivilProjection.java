package com.example.etatCivilPlus.citoyen.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "citoyen_etat_civil_projection",
        indexes = @Index(name = "ix_citoyen_etat_civil_citoyen", columnList = "citoyen_id, occurred_at"),
        uniqueConstraints = @UniqueConstraint(
                name = "uk_citoyen_etat_civil_source", columnNames = {"source_type", "aggregate_id"}))
public class CitoyenEtatCivilProjection {
    @Id
    @Column(name = "projection_key", length = 160)
    private String projectionKey;

    @Column(name = "source_type", nullable = false, length = 30)
    private String sourceType;

    @Column(name = "aggregate_id", nullable = false, length = 100)
    private String aggregateId;

    @Column(name = "citoyen_id", nullable = false, length = 100)
    private String citoyenId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(length = 100)
    private String numero;

    @Column(name = "numero_national", length = 100)
    private String numeroNational;

    @Column(name = "type_acte", length = 100)
    private String typeActe;

    @Column(nullable = false, length = 80)
    private String statut;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public String getProjectionKey() { return projectionKey; }
    public void setProjectionKey(String projectionKey) { this.projectionKey = projectionKey; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getAggregateId() { return aggregateId; }
    public void setAggregateId(String aggregateId) { this.aggregateId = aggregateId; }
    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }
    public UUID getEventId() { return eventId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getNumeroNational() { return numeroNational; }
    public void setNumeroNational(String numeroNational) { this.numeroNational = numeroNational; }
    public String getTypeActe() { return typeActe; }
    public void setTypeActe(String typeActe) { this.typeActe = typeActe; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}
