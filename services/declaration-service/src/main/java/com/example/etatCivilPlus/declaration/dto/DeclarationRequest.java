package com.example.etatCivilPlus.declaration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DeclarationRequest(
        @NotBlank(message = "Le type de déclaration est obligatoire") String type,
        @NotBlank(message = "Le numéro de déclaration est obligatoire") String numero,
        @NotNull(message = "La date de déclaration est obligatoire") LocalDate dateDeclaration,
        @NotBlank(message = "L'identifiant du citoyen est obligatoire") String citoyenId,
        String contenu,
        String statut
) {}