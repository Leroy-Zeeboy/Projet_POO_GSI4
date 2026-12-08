package fr.logecampus.utilisateur.domaine.port;

import java.util.List;

import fr.logecampus.utilisateur.domaine.audit.EntreeAudit;

/** Journal d'audit des actions sensibles, en insertion seule (EF-60). */
public interface JournalAudit {

    void ajouter(EntreeAudit entree);

    List<EntreeAudit> lister(int page, int taille);

    long compter();
}
