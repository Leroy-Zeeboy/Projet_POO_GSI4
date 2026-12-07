package fr.logecampus.paiement.application;

/** Résultat d'une création idempotente : {@code nouveau} est faux si la clé avait déjà été reçue. */
public record Resultat<T>(T valeur, boolean nouveau) {
}
