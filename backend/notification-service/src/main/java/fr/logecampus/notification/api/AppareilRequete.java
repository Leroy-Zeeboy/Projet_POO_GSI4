package fr.logecampus.notification.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Jeton push d'un appareil mobile (Expo). */
public record AppareilRequete(
        @NotBlank(message = "Le jeton est obligatoire.")
        @Size(max = 512, message = "Le jeton fait au plus 512 caractères.") String jeton) {
}
