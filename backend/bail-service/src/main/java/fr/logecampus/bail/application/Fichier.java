package fr.logecampus.bail.application;

/** Fichier reçu d'un client ; le type réel est relu dans le contenu. */
public record Fichier(String nomOriginal, byte[] contenu) {
}
