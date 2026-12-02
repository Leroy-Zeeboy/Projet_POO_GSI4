package cm.voyagecam.reservation.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.util.UUID;

public record Reservation(
        UUID id,
        UUID departId,
        int siegeNumero,
        UUID passagerId,
        String nomPassager,
        int montantFcfa,
        StatutReservation statut,
        Instant expireAt,
        Instant createdAt
) {
    public Reservation {
        if (montantFcfa < 0) throw new BusinessException(400, "MONTANT_INVALIDE", "Montant négatif interdit");
        if (nomPassager == null || nomPassager.isBlank()) throw new BusinessException(400, "PASSAGER_INVALIDE", "Nom obligatoire");
    }

    public Reservation confirmer() {
        if (statut == StatutReservation.EXPIREE || statut == StatutReservation.ANNULEE) {
            throw new BusinessException(409, "RESERVATION_INVALIDE", "Réservation expirée ou annulée");
        }
        return new Reservation(id, departId, siegeNumero, passagerId, nomPassager, montantFcfa,
                StatutReservation.CONFIRMEE, expireAt, createdAt);
    }

    public Reservation expirerSiEnAttente() {
        if (statut != StatutReservation.EN_ATTENTE_PAIEMENT) return this;
        return new Reservation(id, departId, siegeNumero, passagerId, nomPassager, montantFcfa,
                StatutReservation.EXPIREE, expireAt, createdAt);
    }
}
