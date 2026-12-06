package com.example.etatCivilPlus.document.application.port.out;

import java.time.LocalDate;

public interface ActLookup {
    ActView findById(String acteId);

    record ActView(
            Long id,
            String citoyenId,
            String numeroNational,
            boolean immuable,
            String statutValidite,
            LocalDate date,
            String numero,
            String type
    ) {}
}
