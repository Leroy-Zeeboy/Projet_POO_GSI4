package fr.logecampus.momo;

/**
 * Résultat simulé, choisi par la fin du numéro payeur :
 * se termine par 99 → échec ; par 98 → aucun rappel (délai dépassé) ; sinon → succès.
 */
public enum Scenario {
    SUCCES,
    ECHEC,
    SANS_RAPPEL;

    public static Scenario pour(String numero) {
        if (numero.endsWith("99")) {
            return ECHEC;
        }
        if (numero.endsWith("98")) {
            return SANS_RAPPEL;
        }
        return SUCCES;
    }
}
