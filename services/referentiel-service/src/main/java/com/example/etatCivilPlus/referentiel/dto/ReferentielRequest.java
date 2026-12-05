package com.example.etatCivilPlus.referentiel.dto;

import jakarta.validation.constraints.NotBlank;

public record ReferentielRequest(
        @NotBlank(message = "Le code est obligatoire") String code,
        @NotBlank(message = "Le libellé est obligatoire") String libelle,
        @NotBlank(message = "La catégorie est obligatoire") String categorie,
        String description,
        Boolean actif
) {}