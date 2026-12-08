package fr.logecampus.paiement.domaine;

/** Nature d'un paiement de l'étudiant (EF-02, EF-30, EF-36). */
public enum TypePaiement {
    INSCRIPTION,
    CAUTION,
    LOYER;

    /** Seuls la caution et le loyer reviennent à un bailleur (EF-40). */
    public boolean creditBailleur() {
        return this != INSCRIPTION;
    }
}
