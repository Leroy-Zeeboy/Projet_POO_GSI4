package cm.voyagecam.reservation.domain.port;
import cm.voyagecam.reservation.domain.model.Billet;
import java.util.*;

public interface BilletRepositoryPort {
    Billet sauvegarder(Billet billet);
    Optional<Billet> trouverParId(UUID id);
}
