package fr.logecampus.cite.application;

import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

import fr.logecampus.cite.domaine.classement.Criteres;
import fr.logecampus.cite.domaine.classement.Ponderations;
import fr.logecampus.cite.domaine.etatdeslieux.ElementChecklist;

/**
 * Valeurs paramétrables de la cité (EF-61), lues dans application.yml ou les variables d'environnement.
 *
 * @param ponderations         poids des critères publiés, figés dans chaque nouvelle session (RG-14)
 * @param plafondEloignementKm éloignement à partir duquel la note d'éloignement est maximale
 * @param delaiAcceptation     délai laissé à l'étudiant pour accepter la chambre (EF-53)
 * @param photosMax            nombre maximal de photos par état des lieux
 * @param tailleMaxFichier     taille maximale d'une pièce ou d'une photo
 * @param checklist            éléments de la checklist d'état des lieux (G03)
 */
@Validated
@ConfigurationProperties("logecampus.cite")
public record ParametresCite(
        @NotNull @Valid Poids ponderations,
        @Min(1) int plafondEloignementKm,
        @NotNull Duration delaiAcceptation,
        @Min(1) int photosMax,
        @NotNull DataSize tailleMaxFichier,
        @NotEmpty List<@Valid Element> checklist) {

    public record Poids(@Min(0) int inscriptionActive, @Min(0) int eloignement, @Min(0) int situationSociale) {
    }

    public record Element(@NotBlank String code, @NotBlank String libelle) {
    }

    public Criteres criteres() {
        return new Criteres(new Ponderations(ponderations.inscriptionActive(), ponderations.eloignement(),
                ponderations.situationSociale()), plafondEloignementKm);
    }

    public List<ElementChecklist> checklistVierge() {
        return checklist.stream().map(e -> ElementChecklist.vierge(e.code(), e.libelle())).toList();
    }
}
