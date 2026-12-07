package fr.logecampus.maintenance.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Motif de réouverture d'un incident non résolu (EF-48). */
public record ReouvertureRequete(
        @NotBlank(message = "Le motif est obligatoire.")
        @Size(min = 2, max = 500, message = "Le motif fait entre 2 et 500 caractères.") String motif) {
}
