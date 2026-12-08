package fr.logecampus.cite.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejetRequete(@NotBlank(message = "Le motif est obligatoire.") @Size(max = 500) String motif) {
}
