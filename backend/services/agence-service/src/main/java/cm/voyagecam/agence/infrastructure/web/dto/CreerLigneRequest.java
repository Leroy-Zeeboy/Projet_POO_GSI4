package cm.voyagecam.agence.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreerLigneRequest(
        @NotNull UUID agenceId,
        @NotBlank String villeDepart,
        @NotBlank String villeArrivee,
        @Min(100) int prixClassique,
        @Min(100) int prixVip,
        @Min(0) @Max(100) int reductionEnfantPourcent
) {}
