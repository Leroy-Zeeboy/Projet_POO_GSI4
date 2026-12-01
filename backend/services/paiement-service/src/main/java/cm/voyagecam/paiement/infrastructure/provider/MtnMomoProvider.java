package cm.voyagecam.paiement.infrastructure.provider;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.domain.model.ModePaiement;
import cm.voyagecam.paiement.domain.port.PaiementProvider;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class MtnMomoProvider implements PaiementProvider {
    private final CircuitBreakerFactory<?, ?> cbFactory;

    public MtnMomoProvider(CircuitBreakerFactory<?, ?> cbFactory) { this.cbFactory = cbFactory; }

    @Override public ModePaiement mode() { return ModePaiement.MTN_MOMO; }

    @Override
    public String debiter(UUID paiementId, int montantFcfa, String telephone) {
        return cbFactory.create("mtn-momo").run(
                () -> "MOMO-" + paiementId.toString().substring(0, 8).toUpperCase(),
                throwable -> { throw new BusinessException(503, "PAIEMENT_INDISPONIBLE", "Service MTN MoMo indisponible"); }
        );
    }
}
