package fr.logecampus.paiement.domaine;

/** Retrait supérieur au solde virtuel (RG-10). */
public class SoldeInsuffisantException extends RuntimeException {
    public SoldeInsuffisantException() {
        super("Le montant demandé dépasse votre solde.");
    }
}
