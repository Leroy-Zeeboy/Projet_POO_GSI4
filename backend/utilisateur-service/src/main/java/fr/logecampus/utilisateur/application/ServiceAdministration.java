package fr.logecampus.utilisateur.application;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.utilisateur.domaine.audit.EntreeAudit;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.etudiant.EtatInscription;
import fr.logecampus.utilisateur.domaine.port.DepotBailleurs;
import fr.logecampus.utilisateur.domaine.port.DepotEtudiants;
import fr.logecampus.utilisateur.domaine.port.JournalAudit;

/** Journal d'audit (EF-60) et indicateurs du tableau de bord (EF-59). */
@Service
public class ServiceAdministration {

    private final JournalAudit journal;
    private final DepotBailleurs bailleurs;
    private final DepotEtudiants etudiants;

    public ServiceAdministration(JournalAudit journal, DepotBailleurs bailleurs, DepotEtudiants etudiants) {
        this.journal = journal;
        this.bailleurs = bailleurs;
        this.etudiants = etudiants;
    }

    @Transactional(readOnly = true)
    public Page<EntreeAudit> journal(int page, int taille) {
        return new Page<>(journal.lister(page, taille), page, taille, journal.compter());
    }

    @Transactional(readOnly = true)
    public Statistiques statistiques() {
        return new Statistiques(bailleurs.compterParStatut(), etudiants.compterParStatut());
    }

    public record Statistiques(Map<EtatBailleur, Long> bailleursParStatut, Map<EtatInscription, Long> etudiantsParStatut) {
    }
}
