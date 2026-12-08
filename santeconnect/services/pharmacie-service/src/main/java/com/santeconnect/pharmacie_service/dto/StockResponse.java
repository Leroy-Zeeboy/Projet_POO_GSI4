package com.santeconnect.pharmacie_service.dto;

import java.util.List;

public record StockResponse(String codeMedicament, String nom, long stockDisponible,
                            int seuilMinimal, List<LotResponse> lots) { }