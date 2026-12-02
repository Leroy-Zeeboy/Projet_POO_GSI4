package cm.voyagecam.trajet.infrastructure.web.dto;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record BloquerSiegeRequest(@NotNull UUID reservationId) {}
