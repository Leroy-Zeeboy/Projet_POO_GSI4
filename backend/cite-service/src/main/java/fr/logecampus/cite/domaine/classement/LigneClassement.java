package fr.logecampus.cite.domaine.classement;

import java.util.UUID;

/** Une ligne du classement : rang 1 = meilleur score. */
public record LigneClassement(UUID candidatureId, int score, int rang) {
}
