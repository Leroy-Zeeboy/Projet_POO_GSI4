package com.santeconnect.pharmacie_service.exception;

import java.time.LocalDate;

public class LotIncoherentException extends RuntimeException {

    public LotIncoherentException(String numeroLot, LocalDate connue, LocalDate recue) {
        super("Le lot " + numeroLot + " existe déjà avec la date " + connue + ", pas " + recue);
    }
}