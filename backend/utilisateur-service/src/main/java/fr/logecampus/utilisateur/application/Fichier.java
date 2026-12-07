package fr.logecampus.utilisateur.application;

/** Fichier reçu d'un client ; le type réel est relu dans le contenu, jamais dans le nom ni l'en-tête. */
public record Fichier(String nomOriginal, byte[] contenu) {
}
