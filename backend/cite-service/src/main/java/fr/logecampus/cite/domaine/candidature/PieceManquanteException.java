package fr.logecampus.cite.domaine.candidature;

import fr.logecampus.cite.domaine.RegleCiteException;

/** EF-50 : une candidature ne se dépose qu'avec au moins une pièce justificative. */
public class PieceManquanteException extends RegleCiteException {

    public PieceManquanteException() {
        super("Ajoutez au moins une pièce justificative avant de déposer la candidature.");
    }
}
