package cm.voyagecam.reservation.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record ReporterBilletRequest(@NotNull UUID nouveauDepartId, @Min(1) int nouveauSiege, @NotNull Instant nouvelleDateDepart) {}
