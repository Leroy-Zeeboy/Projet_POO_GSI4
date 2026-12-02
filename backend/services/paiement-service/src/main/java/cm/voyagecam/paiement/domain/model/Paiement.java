package cm.voyagecam.paiement.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.util.UUID;

public record Paiement(
        UUID id,
        UUID reservationId,
        int montantFcfa,
        ModePaiement mode,
        StatutPaiement statut,
        String idempotencyKey,
        String referenceExterne,
        Instant createdAt
) {
    public Paiement {
        if (montantFcfa <= 0) throw new BusinessException(400, "MONTANT_INVALIDE", "Le montant doit être > 0");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessException(400, "IDEMPOTENCY_KEY_MANQUANTE", "Clé d'idempotence obligatoire");
        }
    }

    public Paiement marquerReussi(String reference) {
        return new Paiement(id, reservationId, montantFcfa, mode, StatutPaiement.REUSSI, idempotencyKey, reference, createdAt);
    }

    public Paiement marquerEchoue() {
        return new Paiement(id, reservationId, montantFcfa, mode, StatutPaiement.ECHOUE, idempotencyKey, referenceExterne, createdAt);
    }

    public Paiement rembourser() {
        if (statut != StatutPaiement.REUSSI) {
            throw new BusinessException(409, "REMBOURSEMENT_IMPOSSIBLE", "Seul un paiement réussi peut être remboursé");
        }
        return new Paiement(id, reservationId, montantFcfa, mode, StatutPaiement.REMBOURSE, idempotencyKey, referenceExterne, createdAt);
    }
}
