package fr.logecampus.paiement.domaine;

/** États d'un décaissement vers un numéro Mobile Money ; seul le rappel signé de l'opérateur les fait avancer. */
public enum StatutDecaissement implements EtatDecaissement {
    EN_ATTENTE {
        @Override
        public StatutDecaissement confirmer() {
            return CONFIRME;
        }

        @Override
        public StatutDecaissement echouer() {
            return ECHEC;
        }
    },
    CONFIRME,
    ECHEC;

    @Override
    public String nom() {
        return name();
    }
}
