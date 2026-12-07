package fr.logecampus.paiement.domaine;

import java.util.Locale;

/** Opérateurs Mobile Money acceptés. */
public enum Operateur {
    MTN,
    ORANGE;

    public static Operateur depuisChemin(String chemin) {
        return valueOf(chemin.toUpperCase(Locale.ROOT));
    }

    public String chemin() {
        return name().toLowerCase(Locale.ROOT);
    }
}
