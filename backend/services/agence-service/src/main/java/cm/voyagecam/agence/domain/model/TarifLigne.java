package cm.voyagecam.agence.domain.model;
import cm.voyagecam.common.BusinessException;

public record TarifLigne(MontantFCFA prixClassique, MontantFCFA prixVip, int reductionEnfantPourcent) {
    public TarifLigne {
        if (prixVip.valeur() < prixClassique.valeur()) throw new BusinessException(400, "TARIF_INCOHERENT", "VIP >= Classique requis");
        if (reductionEnfantPourcent < 0 || reductionEnfantPourcent > 100) throw new BusinessException(400, "REDUCTION_INVALIDE", "Réduction 0..100 requise");
    }
    public MontantFCFA prixBase(ClasseBus classe) {
        return switch (classe) { case CLASSIQUE -> prixClassique; case VIP -> prixVip; };
    }
}
