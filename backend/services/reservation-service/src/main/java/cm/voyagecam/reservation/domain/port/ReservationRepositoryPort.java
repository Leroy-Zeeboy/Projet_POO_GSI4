package cm.voyagecam.reservation.domain.port;
import cm.voyagecam.reservation.domain.model.*;
import java.util.*;

public interface ReservationRepositoryPort {
    Reservation sauvegarder(Reservation reservation);
    Optional<Reservation> trouverReservation(UUID id);
    Billet sauvegarderBillet(Billet billet);
    Optional<Billet> trouverBillet(UUID id);
}
