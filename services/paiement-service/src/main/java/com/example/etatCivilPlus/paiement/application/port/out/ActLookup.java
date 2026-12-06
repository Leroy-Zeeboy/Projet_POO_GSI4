package com.example.etatCivilPlus.paiement.application.port.out;

import java.time.LocalDate;

public interface ActLookup {
    ActView findById(String acteId);

    record ActView(
            Long id,
            String citoyenId,
            String numeroNational,
            boolean immuable,
            String statutValidite,
            String numero,
            String type,
            LocalDate date
    ) {}
}
