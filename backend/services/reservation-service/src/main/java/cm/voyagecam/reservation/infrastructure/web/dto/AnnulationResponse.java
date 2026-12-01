package cm.voyagecam.reservation.infrastructure.web.dto;
import cm.voyagecam.reservation.domain.model.StatutBillet;
import java.util.UUID;

public record AnnulationResponse(UUID billetId, StatutBillet statut, int montantRembourse) {}
