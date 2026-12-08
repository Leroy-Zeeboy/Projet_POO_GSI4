package fr.logecampus.paiement.domaine;

import fr.logecampus.commun.argent.MontantFcfa;

/** Période de paiement du loyer : un mois ou une année (EF-36, RG-11). */
public enum PeriodeLoyer {
    MOIS(1),
    ANNEE(12);

    private final int nombreDeMois;

    PeriodeLoyer(int nombreDeMois) {
        this.nombreDeMois = nombreDeMois;
    }

    public int nombreDeMois() {
        return nombreDeMois;
    }

    public MontantFcfa montantPour(MontantFcfa loyerMensuel) {
        return loyerMensuel.fois(nombreDeMois);
    }
}
