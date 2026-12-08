package fr.logecampus.maintenance.api;

import jakarta.validation.constraints.Size;

/** Commentaire facultatif du bailleur au moment de marquer l'incident résolu. */
public record ResolutionRequete(
        @Size(max = 500, message = "La réponse fait au plus 500 caractères.") String reponse) {
}
