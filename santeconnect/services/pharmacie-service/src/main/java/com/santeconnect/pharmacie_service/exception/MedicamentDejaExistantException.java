package com.santeconnect.pharmacie_service.exception;

public class MedicamentDejaExistantException extends RuntimeException {

    public MedicamentDejaExistantException(String code) {
        super("Le médicament " + code + " existe déjà");
    }
}