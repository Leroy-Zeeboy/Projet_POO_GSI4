package com.santeconnect.pharmacie_service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DispensationResponse(Long id, String referenceOrdonnance,
                                   LocalDateTime dateDispensation,
                                   List<LigneDispensationResponse> lignes) { }