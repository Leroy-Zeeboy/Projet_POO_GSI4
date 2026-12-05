package com.example.etatCivilPlus.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record DocumentRequest(
        @NotBlank(message = "Le type de document est obligatoire") String type,
        @NotBlank(message = "Le numéro de document est obligatoire") String numero,
        @NotNull(message = "La date du document est obligatoire") LocalDate date,
        @NotBlank(message = "L'identifiant du citoyen est obligatoire") String citoyenId,
        String acteId,
        @NotBlank(message = "Le chemin du fichier est obligatoire") String cheminFichier,
        @NotNull(message = "La taille est obligatoire") Long taille,
        @NotBlank(message = "Le type MIME est obligatoire") String mimeType
) {}