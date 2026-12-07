package fr.logecampus.maintenance.domaine;

/** Bail actif d'un locataire, tel que renvoyé par bail-service (RG-13). */
public record BailActif(String bailId, String logementId, String bailleurId) {
}
