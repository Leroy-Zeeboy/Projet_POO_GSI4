package fr.logecampus.paiement.domaine;

/** Relances de loyer (RG-11) : J-3 avant l'échéance, puis J+1 et J+7 après retard. */
public enum EtapeRelance {
    J_MOINS_3(-3),
    J_PLUS_1(1),
    J_PLUS_7(7);

    private final int decalageJours;

    EtapeRelance(int decalageJours) {
        this.decalageJours = decalageJours;
    }

    public int decalageJours() {
        return decalageJours;
    }
}
