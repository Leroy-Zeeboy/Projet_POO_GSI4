package com.santeconnect.pharmacie_service.dto;

import java.time.LocalDate;

public record LotResponse(Long id, String numeroLot, int quantiteRestante,
                          LocalDate datePeremption, LocalDate dateReception) { }