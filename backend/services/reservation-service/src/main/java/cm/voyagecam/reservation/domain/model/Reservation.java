package cm.voyagecam.reservation.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.util.UUID;

public record Reservation(
        UUID id, UUID departId, int siegeNumero,
        String passagerNom, String passagerTelephone,
        int montantFcfa, Instant dateDepart, StatutReservation statut
) {
    public Reservation confirmer() {
        if (statut != StatutReservation.EN_ATTENTE_PAIEMENT) {
            throw new BusinessException(409, "RESERVATION_NON_PAYABLE", "Réservation non payable dans l'état " + statut);
        }
        return new Reservation(id, departId, siegeNumero, passagerNom, passagerTelephone, montantFcfa, dateDepart, StatutReservation.CONFIRMEE);
    }

    public Reservation expirerSiEnAttente() {
        if (statut != StatutReservation.EN_ATTENTE_PAIEMENT) return this;
        return new Reservation(id, departId, siegeNumero, passagerNom, passagerTelephone, montantFcfa, dateDepart, StatutReservation.EXPIREE);
    }
}
