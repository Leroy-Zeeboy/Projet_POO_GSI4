package com.example.etatCivilPlus.document.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DocumentDTO(
        Long id,
        String type,
        String numero,
        LocalDate date,
        String citoyenId,
        String acteId,
        String cheminFichier,
        Long taille,
        String mimeType,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}