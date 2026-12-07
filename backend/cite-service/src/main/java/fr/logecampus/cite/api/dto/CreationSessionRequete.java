package fr.logecampus.cite.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** EF-49 : résidence, année académique, chambres disponibles et caution de la résidence. */
public record CreationSessionRequete(
        @NotBlank(message = "La résidence est obligatoire.") @Size(max = 150) String residence,
        @NotNull @Pattern(regexp = "\\d{4}-\\d{4}", message = "Format attendu : 2026-2027.") String anneeAcademique,
        @Min(value = 1, message = "Au moins une chambre.") int chambresDisponibles,
        @PositiveOrZero(message = "La caution est un montant positif en FCFA.") long cautionFcfa) {
}
