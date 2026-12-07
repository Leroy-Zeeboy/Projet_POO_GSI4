package fr.logecampus.cite.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import fr.logecampus.cite.domaine.candidature.NiveauEtude;
import fr.logecampus.cite.domaine.classement.SituationSociale;

/** EF-50 : matricule, niveau d'étude et éléments des critères publiés. */
public record CreationCandidatureRequete(
        @NotBlank(message = "Le matricule est obligatoire.") @Size(max = 30) String matricule,
        @NotNull(message = "Le niveau d'étude est obligatoire.") NiveauEtude niveau,
        @NotNull(message = "Indiquez si votre inscription est active.") Boolean inscriptionActive,
        @NotNull @PositiveOrZero @Max(5000) Integer eloignementKm,
        @NotNull(message = "La situation sociale est obligatoire.") SituationSociale situationSociale) {
}
