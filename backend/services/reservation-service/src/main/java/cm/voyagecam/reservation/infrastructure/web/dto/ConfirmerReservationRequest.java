package cm.voyagecam.reservation.infrastructure.web.dto;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record ConfirmerReservationRequest(@NotNull Instant dateDepart) {}
