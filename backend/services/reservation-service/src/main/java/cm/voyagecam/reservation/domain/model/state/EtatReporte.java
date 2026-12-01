package cm.voyagecam.reservation.domain.model.state;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.Billet;
import java.time.Instant;

public class EtatReporte implements EtatBillet {
    private static BusinessException interdit() {
        return new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Un billet déjà reporté ne peut plus être utilisé");
    }
    @Override public Billet embarquer(Billet b) { throw interdit(); }
    @Override public Billet.ResultatAnnulation annuler(Billet b, Instant m) { throw interdit(); }
    @Override public Billet reporter(Billet b, Instant m) { throw interdit(); }
}
