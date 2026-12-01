package cm.voyagecam.reservation.domain.model.state;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.Billet;
import cm.voyagecam.reservation.domain.model.StatutBillet;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class EtatEmis implements EtatBillet {

    @Override
    public Billet embarquer(Billet billet) {
        return billet.avecStatut(StatutBillet.EMBARQUE);
    }

    @Override
    public Billet.ResultatAnnulation annuler(Billet billet, Instant maintenant) {
        Instant limite = billet.dateDepart().minus(2, ChronoUnit.HOURS);
        if (!maintenant.isBefore(limite)) {
            throw new BusinessException(409, "ANNULATION_TARDIVE", "Annulation impossible moins de 2 h avant le départ");
        }
        int pourcent = !maintenant.isAfter(billet.dateDepart().minus(24, ChronoUnit.HOURS)) ? 80 : 50;
        int remboursement = (billet.montantFcfa() * pourcent) / 100;
        return new Billet.ResultatAnnulation(billet.avecStatut(StatutBillet.ANNULE), remboursement);
    }

    @Override
    public Billet reporter(Billet billet, Instant maintenant) {
        Instant limite = billet.dateDepart().minus(2, ChronoUnit.HOURS);
        if (!maintenant.isBefore(limite)) {
            throw new BusinessException(409, "REPORT_TARDIF", "Report impossible moins de 2 h avant le départ");
        }
        return billet.avecStatut(StatutBillet.REPORTE);
    }
}
