package cm.voyagecam.reservation.domain.port;
import cm.voyagecam.reservation.domain.model.Reservation;
import java.util.*;

public interface ReservationRepositoryPort {
    Reservation sauvegarder(Reservation reservation);
    Optional<Reservation> trouverParId(UUID id);
}
