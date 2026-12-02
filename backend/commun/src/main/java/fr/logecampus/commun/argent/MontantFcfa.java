package fr.logecampus.commun.argent;

/**
 * Montant en francs CFA, toujours entier et positif ou nul.
 * Jamais de double ni de float pour de l'argent (AGENTS.md, section 6).
 */
public record MontantFcfa(long valeur) implements Comparable<MontantFcfa> {

    public static final MontantFcfa ZERO = new MontantFcfa(0);

    public MontantFcfa {
        if (valeur < 0) {
            throw new IllegalArgumentException("Un montant ne peut pas être négatif : " + valeur);
        }
    }

    public static MontantFcfa de(long valeur) {
        return new MontantFcfa(valeur);
    }

    public MontantFcfa plus(MontantFcfa autre) {
        return new MontantFcfa(Math.addExact(valeur, autre.valeur));
    }

    public MontantFcfa moins(MontantFcfa autre) {
        return new MontantFcfa(Math.subtractExact(valeur, autre.valeur));
    }

    public MontantFcfa fois(long facteur) {
        return new MontantFcfa(Math.multiplyExact(valeur, facteur));
    }

    /** Loyer annuel = loyer mensuel × 12 (EF-18, RG-11). */
    public MontantFcfa annuel() {
        return fois(12);
    }

    public boolean depasse(MontantFcfa autre) {
        return valeur > autre.valeur;
    }

    @Override
    public int compareTo(MontantFcfa autre) {
        return Long.compare(valeur, autre.valeur);
    }

    @Override
    public String toString() {
        return valeur + " FCFA";
    }
}
