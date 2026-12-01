package cm.voyagecam.reservation.domain.model.state;

import cm.voyagecam.reservation.domain.model.Billet;
import java.time.Instant;

public interface EtatBillet {
    Billet embarquer(Billet billet);
    Billet.ResultatAnnulation annuler(Billet billet, Instant maintenant);
    Billet reporter(Billet billet, Instant maintenant);
}
