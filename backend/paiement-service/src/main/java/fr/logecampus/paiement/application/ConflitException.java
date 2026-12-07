package fr.logecampus.paiement.application;

import java.util.UUID;

/** Conflit métier (HTTP 409) ; {@code paiementId} désigne le paiement déjà existant s'il y en a un. */
public class ConflitException extends RuntimeException {

    private final UUID paiementId;

    public ConflitException(String message) {
        this(message, null);
    }

    public ConflitException(String message, UUID paiementId) {
        super(message);
        this.paiementId = paiementId;
    }

    public UUID paiementId() {
        return paiementId;
    }
}
