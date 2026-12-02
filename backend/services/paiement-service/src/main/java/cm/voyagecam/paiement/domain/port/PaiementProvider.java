package cm.voyagecam.paiement.domain.port;
import cm.voyagecam.paiement.domain.model.ModePaiement;
import java.util.UUID;

public interface PaiementProvider {
    ModePaiement mode();
    String debiter(UUID paiementId, int montantFcfa, String telephone);
}
