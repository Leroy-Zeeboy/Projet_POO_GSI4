package fr.logecampus.cite.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** EF-54 : checklist, nombre de photos, signature et caution restituée (sortie signée seulement). */
public record EtatDesLieuxDto(UUID id, UUID candidatureId, String type, String statut,
        List<ElementEtatDesLieuxDto> elements, int nombrePhotos, Instant signeLe, Long cautionRestitueeFcfa) {
}
