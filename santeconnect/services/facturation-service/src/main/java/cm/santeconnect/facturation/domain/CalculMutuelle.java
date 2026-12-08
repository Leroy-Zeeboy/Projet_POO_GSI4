package cm.santeconnect.facturation.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculMutuelle {

    public RepartitionMutuelle calculer(BigDecimal montantTotal, int tauxPriseEnCharge) {
        if (montantTotal == null || montantTotal.signum() <= 0) {
            throw new IllegalArgumentException("Le montant total doit être strictement positif");
        }
        if (tauxPriseEnCharge < 0 || tauxPriseEnCharge > 100) {
            throw new IllegalArgumentException("Le taux de prise en charge doit être compris entre 0 et 100");
        }
        BigDecimal total = montantTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal partMutuelle = total
                .multiply(BigDecimal.valueOf(tauxPriseEnCharge))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal partPatient = total.subtract(partMutuelle);
        return new RepartitionMutuelle(partMutuelle, partPatient);
    }
}
