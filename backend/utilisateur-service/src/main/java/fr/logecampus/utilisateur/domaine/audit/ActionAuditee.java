package fr.logecampus.utilisateur.domaine.audit;

/** Actions sensibles tracées (EF-60). */
public enum ActionAuditee {
    BAILLEUR_VALIDE,
    BAILLEUR_CORRECTION_DEMANDEE,
    BAILLEUR_REFUSE,
    BAILLEUR_SUSPENDU
}
