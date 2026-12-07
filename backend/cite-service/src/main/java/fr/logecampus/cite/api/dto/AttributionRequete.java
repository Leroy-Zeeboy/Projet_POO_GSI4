package fr.logecampus.cite.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AttributionRequete(@NotBlank(message = "Le numéro de chambre est obligatoire.") @Size(max = 30) String chambre) {
}
