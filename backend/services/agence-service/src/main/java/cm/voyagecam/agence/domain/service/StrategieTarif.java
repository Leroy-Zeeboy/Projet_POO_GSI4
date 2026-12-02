package cm.voyagecam.agence.domain.service;
import cm.voyagecam.agence.domain.model.*;

@FunctionalInterface
public interface StrategieTarif {
    MontantFCFA appliquer(TarifLigne tarif, ClasseBus classe);
}
