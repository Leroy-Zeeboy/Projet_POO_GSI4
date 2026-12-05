package com.example.etatCivilPlus.declaration.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DeclarationDTO(
        Long id,
        String type,
        String numero,
        LocalDate dateDeclaration,
        String citoyenId,
        String contenu,
        String statut,
        String acteId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}