package cm.voyagecam.agence.infrastructure.web.dto;
import jakarta.validation.constraints.NotBlank;

public record CreerAgenceRequest(@NotBlank String nom, @NotBlank String ville, @NotBlank String telephone) {}
