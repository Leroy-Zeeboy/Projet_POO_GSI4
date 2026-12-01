package cm.voyagecam.reservation.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record CreerReservationRequest(
        @NotNull UUID departId,
        @Min(1) int siegeNumero,
        @NotBlank String passagerNom,
        @NotBlank String passagerTelephone,
        @Min(100) int montantFcfa,
        @NotNull Instant dateDepart
) {}
