package cm.voyagecam.reservation.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreerReservationRequest(
        @NotNull UUID departId,
        @Min(1) int siegeNumero,
        @NotNull UUID passagerId,
        @NotBlank String nomPassager,
        @Min(100) int montantFcfa
) {}
