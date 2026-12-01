package cm.voyagecam.paiement.infrastructure.web.dto;
import cm.voyagecam.paiement.domain.model.ModePaiement;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record CreerPaiementRequest(
        @NotNull UUID reservationId,
        @Min(100) int montantFcfa,
        @NotNull ModePaiement mode,
        String telephone,
        @NotNull Instant dateDepart
) {}
