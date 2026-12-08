package com.santeconnect.pharmacie_service.exception;

import java.time.LocalDate;

public class LotPerimeException extends RuntimeException {

    public LotPerimeException(String numeroLot, LocalDate datePeremption) {
        super("Le lot " + numeroLot + " est déjà périmé (date de péremption : " + datePeremption + ")");
    }
}