package com.example.etatCivilPlus.citoyen.application.port.in;

import com.example.etatCivilPlus.citoyen.enums.CitoyenProjectionSource;

import java.time.Instant;
import java.util.UUID;

public record CivilStatusUpdate(UUID eventId, String eventType, Instant occurredAt,
                                CitoyenProjectionSource source, String aggregateId, String citoyenId,
                                String numero, String numeroNational, String typeActe, String statut) {}
