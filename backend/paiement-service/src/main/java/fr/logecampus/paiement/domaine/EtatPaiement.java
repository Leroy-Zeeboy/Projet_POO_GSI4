package fr.logecampus.paiement.domaine;

import fr.logecampus.commun.etat.Etat;

/** Actions possibles sur un paiement ; chaque état n'autorise que les siennes (patron State). */
public interface EtatPaiement extends Etat {

    default StatutPaiement confirmer() {
        throw interdit("confirmer");
    }

    default StatutPaiement echouer() {
        throw interdit("échouer");
    }

    default StatutPaiement rembourser() {
        throw interdit("rembourser");
    }
}
