package fr.logecampus.cite.api.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import fr.logecampus.cite.domaine.etatdeslieux.EtatElement;

/** G03 : éléments constatés de la checklist ; la retenue ne compte qu'à la sortie. */
public record ConstatsRequete(@NotEmpty List<@Valid Constat> elements) {

    public record Constat(
            @NotBlank String code,
            @NotNull(message = "L'état de l'élément est obligatoire.") EtatElement etat,
            @Size(max = 500) String commentaire,
            @PositiveOrZero Long retenueFcfa) {
    }
}
