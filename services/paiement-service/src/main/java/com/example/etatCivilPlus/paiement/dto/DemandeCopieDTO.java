package com.example.etatCivilPlus.paiement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DemandeCopieDTO(
        Long id,
        String citoyenId,
        String acteId,
        String typeCopie,
        String modeRetrait,
        String operateur,
        BigDecimal montant,
        String statut,
        String callbackId,
        LocalDateTime dateTransaction,
        LocalDateTime createdAt
) {}
