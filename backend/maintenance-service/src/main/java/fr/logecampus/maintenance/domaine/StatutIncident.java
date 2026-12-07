package fr.logecampus.maintenance.domaine;

/** Noms stables des états d'un incident, stockés en base et exposés dans l'API (EF-45, RG-13). */
public enum StatutIncident {
    RECU,
    PLANIFIE,
    RESOLU,
    CONFIRME,
    ROUVERT
}
