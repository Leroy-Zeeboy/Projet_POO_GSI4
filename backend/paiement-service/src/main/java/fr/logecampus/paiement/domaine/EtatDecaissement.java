package fr.logecampus.paiement.domaine;

import fr.logecampus.commun.etat.Etat;

/** Actions possibles sur un décaissement (retrait, remboursement, restitution). */
public interface EtatDecaissement extends Etat {

    default StatutDecaissement confirmer() {
        throw interdit("confirmer");
    }

    default StatutDecaissement echouer() {
        throw interdit("échouer");
    }
}
