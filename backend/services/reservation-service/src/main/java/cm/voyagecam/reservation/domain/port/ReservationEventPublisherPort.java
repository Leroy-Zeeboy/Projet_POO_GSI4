package cm.voyagecam.reservation.domain.port;
import cm.voyagecam.reservation.domain.model.Billet;

public interface ReservationEventPublisherPort {
    void publierBilletEmis(Billet billet);
    void publierBilletAnnule(Billet billet);
}
