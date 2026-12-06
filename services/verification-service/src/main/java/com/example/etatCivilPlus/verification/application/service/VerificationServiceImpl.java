package com.example.etatCivilPlus.verification.application.service;

import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.verification.application.port.in.ProjectVerification;
import com.example.etatCivilPlus.verification.application.port.in.VerificationService;
import com.example.etatCivilPlus.verification.application.port.in.VerificationUpdate;
import com.example.etatCivilPlus.verification.application.port.out.VerificationStatusStore;
import com.example.etatCivilPlus.verification.enums.VerificationResult;
import com.example.etatCivilPlus.verification.enums.VerificationStatus;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class VerificationServiceImpl implements VerificationService, ProjectVerification {
    private final VerificationStatusStore statusStore;

    public VerificationServiceImpl(VerificationStatusStore statusStore) {
        this.statusStore = statusStore;
    }

    @Override
    public Map<String, String> verifier(String numeroNational) {
        String status = statusStore.findStatus(numeroNational);
        VerificationResult result = VerificationStatus.REVOQUE.name().equals(status)
                ? VerificationResult.REVOQUE
                : VerificationStatus.ACTIF.name().equals(status)
                ? VerificationResult.AUTHENTIQUE : VerificationResult.INCONNU;
        return Map.of("resultat", result.name());
    }

    @Override
    public Map<String, String> verifierQr(String payload) {
        String numero = payload.substring(payload.lastIndexOf('/') + 1);
        return verifier(numero);
    }

    @Override
    public void projeter(VerificationUpdate update) {
        if (!EventTypes.ACTE_SIGNE.equals(update.eventType())
                && !EventTypes.ACTE_REVOQUE.equals(update.eventType())) {
            return;
        }
        if (update.numeroNational() == null || update.numeroNational().isBlank()) {
            throw new IllegalArgumentException("Event payload is missing numeroNational");
        }
        String status = EventTypes.ACTE_REVOQUE.equals(update.eventType())
                ? VerificationStatus.REVOQUE.name() : VerificationStatus.ACTIF.name();
        statusStore.projectStatus(update.eventId(), update.numeroNational(), status);
    }
}
