package fr.logecampus.bail.infrastructure.evenement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fr.logecampus.bail.application.ServiceReservations;

/** Tâche planifiée RG-06 : les réservations confirmées sans bail signé à l'échéance expirent. Reprise au redémarrage. */
@Component
class ExpirationReservations {

    private static final Logger LOG = LoggerFactory.getLogger(ExpirationReservations.class);

    private final ServiceReservations reservations;

    ExpirationReservations(ServiceReservations reservations) {
        this.reservations = reservations;
    }

    @Scheduled(fixedDelayString = "${logecampus.reservation.verification-expiration:PT5M}")
    void expirer() {
        int nombre = reservations.expirerEchues();
        if (nombre > 0) {
            LOG.info("{} réservation(s) expirée(s)", nombre);
        }
    }
}
