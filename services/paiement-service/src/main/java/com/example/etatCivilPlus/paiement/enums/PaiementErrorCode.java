package com.example.etatCivilPlus.paiement.enums;

import com.example.etatCivilPlus.exceptions.ApiErrorCode;
import org.springframework.http.HttpStatus;

public enum PaiementErrorCode implements ApiErrorCode {
    ACT_CITIZEN_MISMATCH("PAYMENT_ACT_CITIZEN_MISMATCH", "L'acte appartient à un autre citoyen", HttpStatus.CONFLICT),
    ACT_NOT_ACTIVE("PAYMENT_ACT_NOT_ACTIVE", "Seul un acte signé et actif peut être payé", HttpStatus.CONFLICT),
    CALLBACK_INVALID("PAYMENT_CALLBACK_INVALID", "Le statut ou l'identifiant du callback est invalide", HttpStatus.BAD_REQUEST),
    REQUEST_NOT_FOUND("PAYMENT_REQUEST_NOT_FOUND", "Demande de paiement introuvable : %s", HttpStatus.NOT_FOUND),
    REQUEST_FINALIZED("PAYMENT_REQUEST_FINALIZED", "La demande de paiement est déjà finalisée", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus status;

    PaiementErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String code() { return code; }
    @Override public String messageTemplate() { return message; }
    @Override public HttpStatus status() { return status; }
}
