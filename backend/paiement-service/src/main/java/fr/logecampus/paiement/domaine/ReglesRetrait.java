package fr.logecampus.paiement.domaine;

import fr.logecampus.commun.argent.MontantFcfa;

/** RG-10 : bailleur validé, montant ≤ solde virtuel et ≤ liquidités du compte de collecte. */
public final class ReglesRetrait {

    private ReglesRetrait() {
    }

    public static void verifier(boolean bailleurValide, MontantFcfa montant, MontantFcfa solde, MontantFcfa liquidites) {
        if (!bailleurValide) {
            throw new BailleurNonValideException();
        }
        if (montant.equals(MontantFcfa.ZERO)) {
            throw new IllegalArgumentException("Le montant du retrait doit être supérieur à 0 FCFA.");
        }
        if (montant.depasse(solde)) {
            throw new SoldeInsuffisantException();
        }
        if (montant.depasse(liquidites)) {
            throw new LiquiditesInsuffisantesException();
        }
    }
}
