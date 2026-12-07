package fr.logecampus.cite.application;

import fr.logecampus.cite.domaine.RessourceIntrouvableException;

final class Introuvable {

    private Introuvable() {
    }

    static RessourceIntrouvableException session() {
        return new RessourceIntrouvableException("Session de candidatures introuvable.");
    }

    static RessourceIntrouvableException candidature() {
        return new RessourceIntrouvableException("Candidature introuvable.");
    }

    static RessourceIntrouvableException etatDesLieux() {
        return new RessourceIntrouvableException("État des lieux introuvable.");
    }
}
