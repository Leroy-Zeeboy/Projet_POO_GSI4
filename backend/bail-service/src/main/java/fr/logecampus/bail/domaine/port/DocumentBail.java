package fr.logecampus.bail.domaine.port;

import fr.logecampus.bail.domaine.bail.Bail;

/** Génération du bail en PDF (EF-33, PDFBox). */
public interface DocumentBail {

    byte[] generer(Bail bail);
}
