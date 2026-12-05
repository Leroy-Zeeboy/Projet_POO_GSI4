package com.example.etatCivilPlus.acte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ActeRequest(
        @NotBlank(message = "Le type d'acte est obligatoire") String type,
        @NotBlank(message = "Le numéro d'acte est obligatoire") String numero,
        @NotNull(message = "La date d'acte est obligatoire") LocalDate date,
        @NotBlank(message = "L'identifiant du citoyen est obligatoire") String citoyenId,
        String declarationId,
        String contenu
) {}