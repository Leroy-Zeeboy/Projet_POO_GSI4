package fr.logecampus.commun.etat;

/**
 * Base du patron State. Chaque entité à cycle de vie (annonce, bail, paiement…)
 * déclare ses états comme implémentations de cette interface ; une action non
 * permise dans l'état courant appelle {@link #interdit(String)}.
 */
public interface Etat {

    /** Nom stable de l'état, stocké en base et exposé dans l'API. */
    String nom();

    default TransitionInterditeException interdit(String action) {
        return new TransitionInterditeException(nom(), action);
    }
}
