package com.example.etatCivilPlus.document.application.port.in;

import java.util.Map;
import java.util.UUID;

public record DocumentGenerationRequest(
        UUID commandId,
        String commandType,
        Map<String, Object> payload
) {}
