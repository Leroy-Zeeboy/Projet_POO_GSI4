package cm.voyagecam.embarquement.domain.model;
import java.util.UUID;

public record BilletAutorise(UUID billetId, UUID departId, int siegeNumero, String nomPassager, String qrCode, boolean annule) {
    public BilletAutorise marquerAnnule() {
        return new BilletAutorise(billetId, departId, siegeNumero, nomPassager, qrCode, true);
    }
}
