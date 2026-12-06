package com.example.etatCivilPlus.citoyen.dto;

import java.time.Instant;
import java.util.UUID;

public record CitoyenEtatCivilProjectionDTO(
        String sourceType,
        String aggregateId,
        UUID eventId,
        String eventType,
        String numero,
        String numeroNational,
        String typeActe,
        String statut,
        Instant occurredAt
) {}
