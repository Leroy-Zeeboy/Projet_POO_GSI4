package fr.logecampus.cite.api.dto;

import java.time.Instant;
import java.util.UUID;

/** G03 : chambre acceptée, avec ses états des lieux d'entrée et de sortie s'ils existent. */
public record ChambreRemiseDto(UUID candidatureId, String matricule, String chambre, Instant accepteeLe,
        long cautionFcfa, EtatDesLieuxDto entree, EtatDesLieuxDto sortie) {
}
