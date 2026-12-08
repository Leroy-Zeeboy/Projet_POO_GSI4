package fr.logecampus.cite.application;

/** Fichier téléversé, avant contrôle du type réel et de la taille. */
public record FichierRecu(String nom, byte[] contenu) {
}
