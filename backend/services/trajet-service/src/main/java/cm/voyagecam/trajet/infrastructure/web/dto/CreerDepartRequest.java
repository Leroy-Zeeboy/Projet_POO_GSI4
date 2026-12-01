package cm.voyagecam.trajet.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record CreerDepartRequest(
        @NotNull UUID ligneId,
        @NotBlank String villeDepart,
        @NotBlank String villeArrivee,
        @NotNull Instant dateDepart,
        @NotBlank String classeBus,
        @Min(1) int nombreSieges,
        @Min(100) int prixFcfa
) {}
