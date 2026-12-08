package fr.logecampus.paiement.domaine;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import fr.logecampus.commun.argent.MontantFcfa;

/** Échéancier des loyers créé à la signature du bail (EF-36, RG-11). */
public final class Echeancier {

    private Echeancier() {
    }

    /** Une échéance par mois, au même jour que le début du bail (ramené au dernier jour du mois si besoin). */
    public static List<Echeance> generer(LocalDate dateDebut, int dureeMois, MontantFcfa loyerMensuel) {
        if (dureeMois < 1) {
            throw new IllegalArgumentException("La durée du bail doit être d'au moins un mois");
        }
        List<Echeance> echeances = new ArrayList<>(dureeMois);
        for (int i = 0; i < dureeMois; i++) {
            LocalDate date = dateDebut.plusMonths(i);
            echeances.add(Echeance.nouvelle(YearMonth.from(date), date, loyerMensuel));
        }
        return echeances;
    }

    /**
     * Ce que l'étudiant doit payer : MOIS couvre la première échéance impayée, ANNEE les douze suivantes
     * (loyer mensuel × 12), plus la pénalité de chaque échéance couverte passée le délai de grâce.
     */
    public static AppelLoyer appel(List<Echeance> echeances, PeriodeLoyer periode, LocalDate aujourdhui,
            ReglesRetard regles, MontantFcfa penaliteBail) {
        List<Echeance> impayees = echeances.stream().filter(e -> !e.payee()).toList();
        int nombre = periode.nombreDeMois();
        if (impayees.isEmpty()) {
            throw new IllegalStateException("Aucun loyer restant à payer pour ce bail.");
        }
        if (impayees.size() < nombre) {
            throw new IllegalStateException("Il reste moins de " + nombre + " mois à payer : payez au mois.");
        }
        List<Echeance> couvertes = impayees.subList(0, nombre);
        MontantFcfa loyer = periode.montantPour(couvertes.get(0).montant());
        MontantFcfa penalite = couvertes.stream()
                .map(e -> regles.penalite(e, aujourdhui, penaliteBail))
                .reduce(MontantFcfa.ZERO, MontantFcfa::plus);
        return new AppelLoyer(couvertes.stream().map(Echeance::mois).toList(), loyer, penalite);
    }
}
