package cm.voyagecam.reservation.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public interface EtatBillet {
    StatutBillet statut();
    EtatBillet embarquer();
    EtatBillet annuler(Instant dateDepart, Instant maintenant);
    EtatBillet reporter(Instant dateDepart, Instant maintenant);

    static EtatBillet depuisStatut(StatutBillet statut) {
        return switch (statut) {
            case EMIS -> new EtatEmis();
            case EMBARQUE -> new EtatEmbarque();
            case ANNULE -> new EtatAnnule();
            case REPORTE -> new EtatReporte();
        };
    }

    final class EtatEmis implements EtatBillet {
        @Override public StatutBillet statut() { return StatutBillet.EMIS; }
        @Override public EtatBillet embarquer() { return new EtatEmbarque(); }

        @Override
        public EtatBillet annuler(Instant dateDepart, Instant maintenant) {
            if (maintenant.isAfter(dateDepart.minus(2, ChronoUnit.HOURS))) {
                throw new BusinessException(409, "ANNULATION_TARDIVE", "Annulation impossible à moins de 2h du départ");
            }
            return new EtatAnnule();
        }

        @Override
        public EtatBillet reporter(Instant dateDepart, Instant maintenant) {
            if (maintenant.isAfter(dateDepart.minus(2, ChronoUnit.HOURS))) {
                throw new BusinessException(409, "REPORT_TARDIF", "Report impossible à moins de 2h du départ");
            }
            return new EtatReporte();
        }
    }

    final class EtatEmbarque implements EtatBillet {
        @Override public StatutBillet statut() { return StatutBillet.EMBARQUE; }
        @Override public EtatBillet embarquer() { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Déjà embarqué"); }
        @Override public EtatBillet annuler(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet déjà embarqué"); }
        @Override public EtatBillet reporter(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet déjà embarqué"); }
    }

    final class EtatAnnule implements EtatBillet {
        @Override public StatutBillet statut() { return StatutBillet.ANNULE; }
        @Override public EtatBillet embarquer() { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet annulé"); }
        @Override public EtatBillet annuler(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Déjà annulé"); }
        @Override public EtatBillet reporter(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet annulé"); }
    }

    final class EtatReporte implements EtatBillet {
        @Override public StatutBillet statut() { return StatutBillet.REPORTE; }
        @Override public EtatBillet embarquer() { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet déjà reporté"); }
        @Override public EtatBillet annuler(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Billet déjà reporté"); }
        @Override public EtatBillet reporter(Instant d, Instant m) { throw new BusinessException(409, "TRANSITION_BILLET_INVALIDE", "Déjà reporté"); }
    }
}
