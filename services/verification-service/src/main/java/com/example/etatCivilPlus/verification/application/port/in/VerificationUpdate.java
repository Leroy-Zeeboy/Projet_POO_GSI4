package com.example.etatCivilPlus.verification.application.port.in;

import java.util.UUID;

public record VerificationUpdate(UUID eventId, String eventType, String numeroNational) {}
