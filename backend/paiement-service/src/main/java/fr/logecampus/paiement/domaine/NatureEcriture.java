package fr.logecampus.paiement.domaine;

/** Nature d'une écriture du grand livre (mêmes valeurs que les mouvements et transactions de l'API). */
public enum NatureEcriture {
    INSCRIPTION,
    CAUTION,
    LOYER,
    RETRAIT,
    RETRAIT_ANNULE,
    REMBOURSEMENT_CAUTION,
    RESTITUTION_CAUTION;

    public static NatureEcriture de(TypePaiement type) {
        return valueOf(type.name());
    }

    public static NatureEcriture de(NatureDecaissement nature) {
        return valueOf(nature.name());
    }
}
