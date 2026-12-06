package com.example.etatCivilPlus.verification.application.port.out;

import java.util.UUID;

public interface VerificationStatusStore {
    String findStatus(String numeroNational);
    boolean projectStatus(UUID eventId, String numeroNational, String status);
}
