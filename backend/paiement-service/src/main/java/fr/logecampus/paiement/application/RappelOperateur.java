package fr.logecampus.paiement.application;

/** Corps du rappel signé de l'opérateur (contrat RappelOperateur). */
public record RappelOperateur(String referenceOperateur, String referenceClient, String nature, Long montantFcfa,
        String statut) {

    public void verifier() {
        if (blanc(referenceOperateur) || blanc(referenceClient) || montantFcfa == null || montantFcfa < 0
                || !("COLLECTE".equals(nature) || "DECAISSEMENT".equals(nature))
                || !("CONFIRME".equals(statut) || "ECHEC".equals(statut))) {
            throw new IllegalArgumentException("Rappel de l'opérateur incomplet ou invalide.");
        }
    }

    public boolean confirme() {
        return "CONFIRME".equals(statut);
    }

    private static boolean blanc(String s) {
        return s == null || s.isBlank();
    }
}
