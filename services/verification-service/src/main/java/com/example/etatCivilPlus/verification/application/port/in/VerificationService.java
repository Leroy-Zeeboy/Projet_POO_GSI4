package com.example.etatCivilPlus.verification.application.port.in;

import java.util.Map;

public interface VerificationService {
    Map<String, String> verifier(String numeroNational);
    Map<String, String> verifierQr(String payload);
}
