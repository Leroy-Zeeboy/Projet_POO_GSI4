package cm.voyagecam.embarquement.infrastructure.web.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public record ScanEmbarquementRequest(
        @NotNull UUID departId,
        @NotBlank String qrCode,
        String numeroCni,
        String contactUrgence,
        Instant scanneAt
) {}
