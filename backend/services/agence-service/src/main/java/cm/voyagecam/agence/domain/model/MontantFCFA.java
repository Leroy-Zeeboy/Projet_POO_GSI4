package cm.voyagecam.agence.domain.model;
import cm.voyagecam.common.BusinessException;

public record MontantFCFA(int valeur) {
    public MontantFCFA {
        if (valeur < 0) throw new BusinessException(400, "MONTANT_INVALIDE", "Montant négatif interdit");
    }
    public static MontantFCFA de(int valeur) { return new MontantFCFA(valeur); }
    public MontantFCFA appliquerReductionPourcent(int pourcentage) {
        if (pourcentage < 0 || pourcentage > 100) throw new BusinessException(400, "REDUCTION_INVALIDE", "Pourcentage invalide");
        return new MontantFCFA((this.valeur * (100 - pourcentage)) / 100);
    }
}
