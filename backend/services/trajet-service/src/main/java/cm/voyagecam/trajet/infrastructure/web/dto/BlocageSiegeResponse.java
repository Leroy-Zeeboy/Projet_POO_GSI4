package cm.voyagecam.trajet.infrastructure.web.dto;
import java.time.Instant;
import java.util.UUID;

public record BlocageSiegeResponse(UUID departId, int siegeNumero, UUID reservationId, Instant expireAt) {}
