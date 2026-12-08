package com.santeconnect.pharmacie_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record LigneDispensationRequest(
        @NotBlank String codeMedicament,
        @Positive int quantite) { }