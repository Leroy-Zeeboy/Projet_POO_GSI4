package fr.logecampus.recherche.api;

import java.util.List;

/**
 * DTO du catalogue. La carte publique ne contient que les champs d'EF-01 :
 * jamais d'adresse, de caution, d'équipements, de photo, de position ni de bailleur (RG-02).
 */
public final class Dtos {

    private Dtos() {
    }

    public record CartePublique(String logementId, String titre, String type, String campus, int distanceMinutes,
            long loyerMensuelFcfa, long loyerAnnuelFcfa, boolean verifie, boolean visiteDisponible,
            int placesRestantes) {
    }

    public record Position(double latitude, double longitude) {
    }

    public record CarteInscrit(String logementId, String titre, String type, String campus, int distanceMinutes,
            long loyerMensuelFcfa, long loyerAnnuelFcfa, boolean verifie, boolean visiteDisponible,
            int placesRestantes, List<String> equipements, Position position) {
    }

    public record PageCartes<T>(List<T> elements, int page, int taille, long total, List<String> conseils) {
    }

    public record CampusResume(String code, String libelle, long nombreAnnonces) {
    }

    public record PointCarte(String logementId, String titre, long loyerMensuelFcfa, Position position) {
    }

    public record Carte(List<PointCarte> points, boolean tronque) {
    }
}
