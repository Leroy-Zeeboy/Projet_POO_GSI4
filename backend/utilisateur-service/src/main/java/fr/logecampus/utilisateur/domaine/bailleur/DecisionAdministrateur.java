package fr.logecampus.utilisateur.domaine.bailleur;

/** Décision de l'administrateur sur un compte en attente (EF-56). */
public enum DecisionAdministrateur {
    VALIDER,
    DEMANDER_CORRECTION,
    REFUSER;

    public boolean exigeMotif() {
        return this != VALIDER;
    }
}
