package com.santeconnect.patient_service;

public class PatientDejaExistantException extends RuntimeException {
    public PatientDejaExistantException(String message) {
        super(message);
    }
}
