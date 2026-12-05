package com.example.etatCivilPlus.acte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ActeDTO(
        Long id,
        String type,
        String numero,
        LocalDate date,
        String citoyenId,
        String contenu,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String declarationId,
        String numeroNational,
        String qrCodeUrl,
        LocalDateTime dateSignature,
        String officierSignataireId,
        boolean immuable,
        String statutValidite
) {}