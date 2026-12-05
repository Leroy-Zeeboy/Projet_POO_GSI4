package com.example.etatCivilPlus.referentiel.dto;

import java.time.LocalDateTime;

public record ReferentielDTO(
        Long id,
        String code,
        String libelle,
        String categorie,
        String description,
        Boolean actif,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}