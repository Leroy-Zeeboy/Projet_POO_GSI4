package fr.logecampus.cite.application;

import fr.logecampus.cite.domaine.candidature.Candidature;

/** Ligne du classement affichée en G02 : rang, score et candidature. */
public record LigneClassementVue(Candidature candidature, int rang, int score, boolean retenue) {
}
