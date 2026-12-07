package fr.logecampus.cite.domaine.classement;

import java.util.Objects;

/**
 * Critères publiés d'une session (EF-49, RG-14) : inscription active, éloignement, situation sociale.
 * Chaque critère est noté sur 100 puis multiplié par sa pondération ; tout est entier pour que
 * le classement soit exactement reproductible.
 *
 * @param plafondEloignementKm éloignement à partir duquel la note d'éloignement vaut 100
 */
public record Criteres(Ponderations ponderations, int plafondEloignementKm) {

    public static final int NOTE_MAX = 100;

    public Criteres {
        Objects.requireNonNull(ponderations, "ponderations");
        if (plafondEloignementKm <= 0) {
            throw new IllegalArgumentException("Le plafond d'éloignement doit être positif.");
        }
    }

    public int score(CandidatAClasser candidat) {
        int noteInscription = candidat.inscriptionActive() ? NOTE_MAX : 0;
        int noteEloignement = Math.min(candidat.eloignementKm(), plafondEloignementKm) * NOTE_MAX / plafondEloignementKm;
        int noteSociale = candidat.situationSociale().note();
        return ponderations.inscriptionActive() * noteInscription
                + ponderations.eloignement() * noteEloignement
                + ponderations.situationSociale() * noteSociale;
    }
}
