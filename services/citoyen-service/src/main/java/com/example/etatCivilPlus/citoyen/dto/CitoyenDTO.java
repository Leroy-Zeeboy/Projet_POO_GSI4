package com.example.etatCivilPlus.citoyen.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CitoyenDTO(
        Long id,
        String nom,
        String prenoms,
        LocalDate dateNaissance,
        String lieuNaissance,
        String sexe,
        String nationalite,
        String adresse,
        String email,
        String telephone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}