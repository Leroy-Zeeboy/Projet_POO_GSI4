package fr.logecampus.cite.domaine.classement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * EF-52 : classement par score pondéré, reproductible (critère d'acceptation 9).
 * À score égal, la candidature déposée la première passe devant ; à dépôt simultané,
 * l'identifiant départage, pour qu'un même jeu de candidatures donne toujours le même ordre.
 */
public final class Classement {

    private Classement() {
    }

    public static List<LigneClassement> classer(List<CandidatAClasser> candidats, Criteres criteres) {
        record Note(CandidatAClasser candidat, int score) {
        }
        List<Note> notes = candidats.stream()
                .map(c -> new Note(c, criteres.score(c)))
                .sorted(Comparator.comparingInt(Note::score).reversed()
                        .thenComparing(n -> n.candidat().deposeeLe())
                        .thenComparing(n -> n.candidat().candidatureId()))
                .toList();
        List<LigneClassement> lignes = new ArrayList<>(notes.size());
        for (int i = 0; i < notes.size(); i++) {
            lignes.add(new LigneClassement(notes.get(i).candidat().candidatureId(), notes.get(i).score(), i + 1));
        }
        return List.copyOf(lignes);
    }
}
