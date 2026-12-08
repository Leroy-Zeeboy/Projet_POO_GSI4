package cm.santeconnect.facturation.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class PaiementMobileMoney {

    public ResultatPaiement payer(String telephone, OperateurMobileMoney operateur, BigDecimal montant) {
        if (telephone == null || !telephone.matches("^6[0-9]{8}$")) {
            throw new IllegalArgumentException("Numéro camerounais invalide (9 chiffres commençant par 6 attendu)");
        }
        if (montant == null || montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
        if (telephone.endsWith("00")) {
            return new ResultatPaiement(StatutPaiement.ECHEC, null, "Solde insuffisant ou transaction refusée");
        }
        String reference = operateur.name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new ResultatPaiement(StatutPaiement.SUCCES, reference, "Paiement accepté");
    }
}
