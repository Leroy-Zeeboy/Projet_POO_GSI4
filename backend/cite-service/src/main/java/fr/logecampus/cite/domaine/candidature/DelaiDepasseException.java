package fr.logecampus.cite.domaine.candidature;

import fr.logecampus.cite.domaine.RegleCiteException;

/** EF-53 : la chambre ne peut plus être acceptée après la date limite. */
public class DelaiDepasseException extends RegleCiteException {

    public DelaiDepasseException() {
        super("Le délai pour accepter la chambre est dépassé.");
    }
}
