package fr.logecampus.cite.api.dto;

import java.time.Instant;
import java.util.UUID;

public record SessionDto(UUID id, String residence, String anneeAcademique, int chambresDisponibles,
        long cautionFcfa, String etat, CriteresDto criteres, Instant ouverteLe, Instant clotureeLe,
        Instant listeValideeLe) {
}
