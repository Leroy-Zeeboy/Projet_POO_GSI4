package fr.logecampus.paiement.domaine;

import java.time.LocalDate;
import java.util.List;

import fr.logecampus.commun.argent.MontantFcfa;

/** RG-12 : caution restituée = caution − dégradations − loyers impayés, jamais négative. */
public record DecompteCaution(MontantFcfa caution, MontantFcfa degradations, MontantFcfa loyersImpayes,
        MontantFcfa montantRestitue) {

    public static DecompteCaution calculer(MontantFcfa caution, MontantFcfa degradations, MontantFcfa loyersImpayes) {
        long reste = caution.valeur() - degradations.valeur() - loyersImpayes.valeur();
        return new DecompteCaution(caution, degradations, loyersImpayes, MontantFcfa.de(Math.max(0, reste)));
    }

    /** Loyers échus au plus tard à la date de sortie et non payés. */
    public static MontantFcfa loyersImpayes(List<Echeance> echeances, LocalDate dateSortie) {
        return echeances.stream()
                .filter(e -> !e.payee() && !e.dateEcheance().isAfter(dateSortie))
                .map(Echeance::montant)
                .reduce(MontantFcfa.ZERO, MontantFcfa::plus);
    }
}
