package com.example.etatCivilPlus.paiement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

import java.math.BigDecimal;

public record DemandeCopieRequest(
        @NotBlank String citoyenId,
        @NotBlank String acteId,
        @NotBlank String typeCopie,
        @NotBlank String modeRetrait,
        String operateur,
        @DecimalMin(value = "0", inclusive = true) BigDecimal montant,
        @Email String email,
        String telephone
) {}
