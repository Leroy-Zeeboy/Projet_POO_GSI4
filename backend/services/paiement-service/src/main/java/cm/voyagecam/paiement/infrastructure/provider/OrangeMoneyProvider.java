package cm.voyagecam.paiement.infrastructure.provider;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.domain.model.ModePaiement;
import cm.voyagecam.paiement.domain.port.PaiementProvider;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class OrangeMoneyProvider implements PaiementProvider {
    private final CircuitBreakerFactory<?, ?> cbFactory;

    public OrangeMoneyProvider(CircuitBreakerFactory<?, ?> cbFactory) { this.cbFactory = cbFactory; }

    @Override public ModePaiement mode() { return ModePaiement.ORANGE_MONEY; }

    @Override
    public String debiter(UUID paiementId, int montantFcfa, String telephone) {
        return cbFactory.create("orange-money").run(
                () -> "OM-" + paiementId.toString().substring(0, 8).toUpperCase(),
                throwable -> { throw new BusinessException(503, "PAIEMENT_INDISPONIBLE", "Service Orange Money indisponible"); }
        );
    }
}
