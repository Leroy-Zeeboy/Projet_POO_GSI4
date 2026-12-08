package com.service.elobo.Controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record CreerConsultationRequest(
        @NotNull UUID patientId,
        @NotNull UUID medecinId,
        @NotNull LocalDateTime dateHeure,
        @NotBlank String motif
) {
}
