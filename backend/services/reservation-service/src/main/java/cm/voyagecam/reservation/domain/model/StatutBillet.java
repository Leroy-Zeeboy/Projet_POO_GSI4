package cm.voyagecam.reservation.domain.model;

import cm.voyagecam.reservation.domain.model.state.*;

public enum StatutBillet {
    EMIS(new EtatEmis()),
    EMBARQUE(new EtatEmbarque()),
    ANNULE(new EtatAnnule()),
    REPORTE(new EtatReporte());

    private final EtatBillet etat;

    StatutBillet(EtatBillet etat) { this.etat = etat; }

    public EtatBillet etat() { return etat; }
}
