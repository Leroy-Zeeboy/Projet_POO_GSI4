package fr.logecampus.utilisateur.application;

import java.util.List;

/** Page de résultats. */
public record Page<T>(List<T> contenu, int page, int taille, long total) {
}
