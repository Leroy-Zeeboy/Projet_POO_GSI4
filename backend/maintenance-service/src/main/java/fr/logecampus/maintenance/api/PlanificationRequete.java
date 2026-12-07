package fr.logecampus.maintenance.api;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Réponse du bailleur et date d'intervention facultative (EF-45). */
public record PlanificationRequete(
        @NotBlank(message = "La réponse au locataire est obligatoire.")
        @Size(min = 2, max = 500, message = "La réponse fait entre 2 et 500 caractères.") String reponse,
        Instant dateIntervention) {
}
