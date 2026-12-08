package com.santeconnect.pharmacie_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MedicamentRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 150) String nom,
        @PositiveOrZero int seuilMinimal) { }