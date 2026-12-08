package com.santeconnect.pharmacie_service.exception;

public class MedicamentInconnuException extends RuntimeException {

    public MedicamentInconnuException(String code) {
        super("Médicament inconnu : " + code);
    }
}