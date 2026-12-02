package cm.voyagecam.embarquement.domain.model;
import java.time.Instant;
import java.util.UUID;

public record EmbarquementPassager(
        UUID id,
        UUID departId,
        UUID billetId,
        int siegeNumero,
        String nomPassager,
        String numeroCni,
        String contactUrgence,
        Instant scanneAt
) {
    public boolean estCompletPourManifeste() {
        return nomPassager != null && !nomPassager.isBlank()
                && numeroCni != null && !numeroCni.isBlank()
                && contactUrgence != null && !contactUrgence.isBlank();
    }
}
