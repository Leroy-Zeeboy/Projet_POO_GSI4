package cm.voyagecam.reservation.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.port.*;
import cm.voyagecam.reservation.domain.service.SignateurQR;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReservationApplicationService {

    private final ReservationRepositoryPort repo;
    private final TrajetPort trajetPort;
    private final ReservationEventPublisherPort eventPublisher;
    private final SignateurQR signateur = new SignateurQR();
    private final String qrSecret;

    public ReservationApplicationService(
            ReservationRepositoryPort repo,
            TrajetPort trajetPort,
            ReservationEventPublisherPort eventPublisher,
            @Value("${voyagecam.qr.hmac-secret:dev-secret}") String qrSecret) {
        this.repo = repo;
        this.trajetPort = trajetPort;
        this.eventPublisher = eventPublisher;
        this.qrSecret = qrSecret;
    }

    public Reservation creerReservation(UUID departId, int siegeNumero, UUID passagerId, String nomPassager, int montantFcfa) {
        UUID resId = UUID.randomUUID();
        Instant expireAt = trajetPort.bloquerSiege(departId, siegeNumero, resId);
        Reservation r = new Reservation(resId, departId, siegeNumero, passagerId, nomPassager,
                montantFcfa, StatutReservation.EN_ATTENTE_PAIEMENT, expireAt, Instant.now());
        return repo.sauvegarder(r);
    }

    public Billet confirmerApresPaiement(UUID reservationId, Instant dateDepart) {
        Reservation r = repo.trouverReservation(reservationId)
                .orElseThrow(() -> new BusinessException(404, "RESERVATION_INTROUVABLE", "Réservation introuvable"));
        Reservation confirmee = r.confirmer();
        repo.sauvegarder(confirmee);
        trajetPort.confirmerSiege(r.departId(), r.siegeNumero());

        UUID billetId = UUID.randomUUID();
        String qr = signateur.signer(billetId, r.departId(), qrSecret);
        Billet billet = new Billet(billetId, r.id(), r.departId(), r.siegeNumero(),
                r.nomPassager(), dateDepart, StatutBillet.EMIS, qr);
        Billet saved = repo.sauvegarderBillet(billet);
        eventPublisher.publierBilletEmis(saved);
        return saved;
    }

    public Reservation trouverReservation(UUID id) {
        return repo.trouverReservation(id)
                .orElseThrow(() -> new BusinessException(404, "RESERVATION_INTROUVABLE", "Réservation introuvable"));
    }

    public void expirerReservation(UUID id) {
        repo.trouverReservation(id).ifPresent(r -> repo.sauvegarder(r.expirerSiEnAttente()));
    }

    public Billet annulerBillet(UUID billetId, Instant maintenant) {
        Billet b = repo.trouverBillet(billetId)
                .orElseThrow(() -> new BusinessException(404, "BILLET_INTROUVABLE", "Billet introuvable"));
        b.annuler(maintenant);
        Billet saved = repo.sauvegarderBillet(b);
        eventPublisher.publierBilletAnnule(saved);
        return saved;
    }

    public Billet reporterBillet(UUID billetId, Instant maintenant) {
        Billet b = repo.trouverBillet(billetId)
                .orElseThrow(() -> new BusinessException(404, "BILLET_INTROUVABLE", "Billet introuvable"));
        b.reporter(maintenant);
        return repo.sauvegarderBillet(b);
    }
}
