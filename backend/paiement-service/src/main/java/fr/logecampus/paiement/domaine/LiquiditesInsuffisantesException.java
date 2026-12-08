package fr.logecampus.paiement.domaine;

/** Retrait supérieur aux liquidités du compte de collecte (RG-10). */
public class LiquiditesInsuffisantesException extends RuntimeException {
    public LiquiditesInsuffisantesException() {
        super("Retrait impossible pour le moment : liquidités du compte de collecte insuffisantes.");
    }
}
