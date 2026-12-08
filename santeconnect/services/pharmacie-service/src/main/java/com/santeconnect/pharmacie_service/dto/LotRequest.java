package com.santeconnect.pharmacie_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LotRequest(
        @NotBlank @Size(max = 50) String numeroLot,
        @Positive int quantite,
        @NotNull LocalDate datePeremption) { }