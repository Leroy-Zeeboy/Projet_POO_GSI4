package cm.voyagecam.paiement.infrastructure.provider;

import cm.voyagecam.paiement.domain.model.ModePaiement;
import cm.voyagecam.paiement.domain.port.PaiementProvider;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class EspecesProvider implements PaiementProvider {
    @Override public ModePaiement mode() { return ModePaiement.ESPECES; }

    @Override
    public String debiter(UUID paiementId, int montantFcfa, String telephone) {
        return "ESP-" + paiementId.toString().substring(0, 8).toUpperCase();
    }
}
