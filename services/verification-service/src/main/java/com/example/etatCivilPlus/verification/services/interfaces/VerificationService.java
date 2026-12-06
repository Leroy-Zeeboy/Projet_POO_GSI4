package com.example.etatCivilPlus.verification.services.interfaces;

import com.example.etatCivilPlus.events.BusinessEvent;

import java.util.Map;

public interface VerificationService {
    Map<String, String> verifier(String numeroNational);
    Map<String, String> verifierQr(String payload);
    void projeter(BusinessEvent event);
}
