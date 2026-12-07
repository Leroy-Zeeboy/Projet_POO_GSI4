package fr.logecampus.paiement.domaine;

import java.time.LocalDate;
import java.time.YearMonth;

import fr.logecampus.commun.argent.MontantFcfa;

/** Une échéance mensuelle de loyer. */
public record Echeance(YearMonth mois, LocalDate dateEcheance, MontantFcfa montant, boolean payee, String quittanceNumero) {

    public static Echeance nouvelle(YearMonth mois, LocalDate dateEcheance, MontantFcfa montant) {
        return new Echeance(mois, dateEcheance, montant, false, null);
    }

    public Echeance payer(String quittance) {
        if (payee) {
            throw new IllegalStateException("Échéance " + mois + " déjà payée");
        }
        return new Echeance(mois, dateEcheance, montant, true, quittance);
    }
}
