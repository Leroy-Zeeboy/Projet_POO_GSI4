package fr.logecampus.paiement.domaine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Retard, pénalité et relances (EF-39, RG-11).
 * Une échéance est en retard dès le lendemain de sa date ; la pénalité du bail s'applique une fois,
 * après le délai de grâce (paramétrable, proposé à 5 jours).
 */
public record ReglesRetard(int delaiGraceJours) {

    public ReglesRetard {
        if (delaiGraceJours < 0) {
            throw new IllegalArgumentException("Le délai de grâce ne peut pas être négatif");
        }
    }

    public StatutEcheance statut(Echeance echeance, LocalDate aujourdhui) {
        if (echeance.payee()) {
            return StatutEcheance.PAYE;
        }
        return aujourdhui.isAfter(echeance.dateEcheance()) ? StatutEcheance.EN_RETARD : StatutEcheance.A_PAYER;
    }

    public MontantFcfa penalite(Echeance echeance, LocalDate aujourdhui, MontantFcfa penaliteBail) {
        if (echeance.payee()) {
            return MontantFcfa.ZERO;
        }
        LocalDate finDeGrace = echeance.dateEcheance().plusDays(delaiGraceJours);
        return aujourdhui.isAfter(finDeGrace) ? penaliteBail : MontantFcfa.ZERO;
    }

    /** Étapes de relance atteintes à cette date pour une échéance impayée (le rattrapage d'un jour manqué est inclus). */
    public List<EtapeRelance> relancesDues(Echeance echeance, LocalDate aujourdhui) {
        List<EtapeRelance> etapes = new ArrayList<>();
        if (echeance.payee()) {
            return etapes;
        }
        for (EtapeRelance etape : EtapeRelance.values()) {
            LocalDate date = echeance.dateEcheance().plusDays(etape.decalageJours());
            boolean atteinte = !aujourdhui.isBefore(date);
            boolean encoreUtile = etape != EtapeRelance.J_MOINS_3 || !aujourdhui.isAfter(echeance.dateEcheance());
            if (atteinte && encoreUtile) {
                etapes.add(etape);
            }
        }
        return etapes;
    }
}
