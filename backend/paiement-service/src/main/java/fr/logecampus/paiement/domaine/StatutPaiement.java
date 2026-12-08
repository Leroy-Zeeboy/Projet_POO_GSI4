package fr.logecampus.paiement.domaine;

/**
 * États d'un paiement. Le passage à CONFIRME ou ECHEC ne se fait que sur le rappel signé de l'opérateur (RG-09).
 */
public enum StatutPaiement implements EtatPaiement {
    EN_ATTENTE {
        @Override
        public StatutPaiement confirmer() {
            return CONFIRME;
        }

        @Override
        public StatutPaiement echouer() {
            return ECHEC;
        }
    },
    CONFIRME {
        @Override
        public StatutPaiement rembourser() {
            return REMBOURSE;
        }
    },
    ECHEC,
    REMBOURSE;

    @Override
    public String nom() {
        return name();
    }
}
