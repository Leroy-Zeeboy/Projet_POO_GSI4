package fr.logecampus.paiement.domaine;

import java.time.YearMonth;
import java.util.List;

import fr.logecampus.commun.argent.MontantFcfa;

/** Montant à payer pour une période de loyer : loyers des mois couverts + pénalités de retard. */
public record AppelLoyer(List<YearMonth> moisCouverts, MontantFcfa loyer, MontantFcfa penalite) {

    public MontantFcfa total() {
        return loyer.plus(penalite);
    }
}
