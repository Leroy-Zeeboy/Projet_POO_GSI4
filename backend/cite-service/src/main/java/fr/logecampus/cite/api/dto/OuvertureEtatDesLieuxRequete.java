package fr.logecampus.cite.api.dto;

import jakarta.validation.constraints.NotNull;

import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;

public record OuvertureEtatDesLieuxRequete(@NotNull(message = "Le type est obligatoire.") TypeEtatDesLieux type) {
}
