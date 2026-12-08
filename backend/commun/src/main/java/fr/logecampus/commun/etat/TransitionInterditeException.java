package fr.logecampus.commun.etat;

/** Transition refusée par l'état courant ; traduite en HTTP 409 par le gestionnaire d'erreurs. */
public class TransitionInterditeException extends RuntimeException {

    private final String etat;
    private final String action;

    public TransitionInterditeException(String etat, String action) {
        super("Action « " + action + " » impossible dans l'état « " + etat + " »");
        this.etat = etat;
        this.action = action;
    }

    public String getEtat() {
        return etat;
    }

    public String getAction() {
        return action;
    }
}
