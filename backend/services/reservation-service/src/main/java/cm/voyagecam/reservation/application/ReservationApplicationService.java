package cm.voyagecam.reservation.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.port.*;
import cm.voyagecam.reservation.domain.service.GenererQrImage;
import cm.voyagecam.reservation.domain.service.SigneurQrHmac;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReservationApplicationService {

    private final ReservationRepositoryPort reservationRepo;
    private final BilletRepositoryPort billetRepo;
    private final TrajetClientPort trajetClient;
    private final ReservationEventPublisherPort eventPublisher;
    private final SigneurQrHmac signeurQr;

    public ReservationApplicationService(ReservationRepositoryPort reservationRepo, BilletRepositoryPort billetRepo,
                                         TrajetClientPort trajetClient, ReservationEventPublisherPort eventPublisher,
                                         SigneurQrHmac signeurQr) {
        this.reservationRepo = reservationRepo;
        this.billetRepo = billetRepo;
        this.trajetClient = trajetClient;
        this.eventPublisher = eventPublisher;
        this.signeurQr = signeurQr;
    }

    public Reservation creerReservation(UUID departId, int siegeNumero, String nom, String tel, int montant, Instant dateDepart) {
        UUID resId = UUID.randomUUID();
        trajetClient.bloquerSiege(departId, siegeNumero, resId);
        Reservation r = new Reservation(resId, departId, siegeNumero, nom, tel, montant, dateDepart, StatutReservation.EN_ATTENTE_PAIEMENT);
        return reservationRepo.sauvegarder(r);
    }

    public Billet confirmerApresPaiement(UUID reservationId) {
        Reservation res = reservationRepo.trouverParId(reservationId)
                .orElseThrow(() -> new BusinessException(404, "RESERVATION_INTROUVABLE", "Réservation introuvable"));
        Reservation confirmee = reservationRepo.sauvegarder(res.confirmer());
        trajetClient.confirmerSiege(confirmee.departId(), confirmee.siegeNumero());

        UUID billetId = UUID.randomUUID();
        String qr = signeurQr.genererContenuSigne(billetId, confirmee.departId(), confirmee.siegeNumero());
        Billet billet = billetRepo.sauvegarder(new Billet(billetId, confirmee.id(), confirmee.departId(),
                confirmee.siegeNumero(), confirmee.passagerNom(), confirmee.passagerTelephone(),
                confirmee.montantFcfa(), confirmee.dateDepart(), StatutBillet.EMIS, qr));
        eventPublisher.publierBilletEmis(billet);
        return billet;
    }

    public Billet.ResultatAnnulation annulerBillet(UUID billetId, Instant maintenant) {
        Billet b = obtenirBillet(billetId);
        Billet.ResultatAnnulation resultat = b.annuler(maintenant);
        Billet sauvegarde = billetRepo.sauvegarder(resultat.billetAnnule());
        return new Billet.ResultatAnnulation(sauvegarde, resultat.montantRembourse());
    }

    public Billet reporterBillet(UUID billetId, UUID nouveauDepartId, int nouveauSiege, Instant nouvelleDateDepart, Instant maintenant) {
        Billet ancien = obtenirBillet(billetId);
        billetRepo.sauvegarder(ancien.reporter(maintenant));

        UUID nouvelleResId = UUID.randomUUID();
        trajetClient.bloquerSiege(nouveauDepartId, nouveauSiege, nouvelleResId);
        trajetClient.confirmerSiege(nouveauDepartId, nouveauSiege);
        reservationRepo.sauvegarder(new Reservation(nouvelleResId, nouveauDepartId, nouveauSiege,
                ancien.passagerNom(), ancien.passagerTelephone(), ancien.montantFcfa(), nouvelleDateDepart, StatutReservation.CONFIRMEE));

        UUID nouveauBilletId = UUID.randomUUID();
        String qr = signeurQr.genererContenuSigne(nouveauBilletId, nouveauDepartId, nouveauSiege);
        Billet nouveau = billetRepo.sauvegarder(new Billet(nouveauBilletId, nouvelleResId, nouveauDepartId, nouveauSiege,
                ancien.passagerNom(), ancien.passagerTelephone(), ancien.montantFcfa(), nouvelleDateDepart, StatutBillet.EMIS, qr));
        eventPublisher.publierBilletEmis(nouveau);
        return nouveau;
    }

    public Billet obtenirBillet(UUID billetId) {
        return billetRepo.trouverParId(billetId)
                .orElseThrow(() -> new BusinessException(404, "BILLET_INTROUVABLE", "Billet introuvable"));
    }

    public byte[] obtenirQrPng(UUID billetId) {
        return GenererQrImage.enPng(obtenirBillet(billetId).qrContenu(), 240);
    }
}
